package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTeacherService
import com.example.ai.TeacherVoiceEngine
import com.example.ai.VoicePlaybackState
import com.example.data.AvatarOption
import com.example.data.FlashcardItem
import com.example.data.PodcastEpisode
import com.example.data.QuestLog
import com.example.data.StudentProfile
import com.example.data.StudentRepository
import com.example.data.UploadedLessonFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

private const val TAG = "StudentVM"
private const val MAX_INLINE_BYTES = 18 * 1024 * 1024 // Keep safely under 20MB Gemini inline limit

data class ActionNotice(
    val message: String,
    val isError: Boolean = false
)

sealed interface AiGenState {
    data object Idle : AiGenState
    data class Generating(val status: String) : AiGenState
    data class Error(val message: String) : AiGenState
}

sealed interface TeacherQaState {
    data object Idle : TeacherQaState
    data object Thinking : TeacherQaState
    data class Answered(val answer: String) : TeacherQaState
    data class Error(val message: String) : TeacherQaState
}

class StudentViewModel(
    private val repository: StudentRepository,
    private val aiTeacherService: AiTeacherService,
    private val voiceEngine: TeacherVoiceEngine
) : ViewModel() {

    private val _notice = MutableStateFlow<ActionNotice?>(null)
    val notice: StateFlow<ActionNotice?> = _notice.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _aiGenState = MutableStateFlow<AiGenState>(AiGenState.Idle)
    val aiGenState: StateFlow<AiGenState> = _aiGenState.asStateFlow()

    private val _teacherQaState = MutableStateFlow<TeacherQaState>(TeacherQaState.Idle)
    val teacherQaState: StateFlow<TeacherQaState> = _teacherQaState.asStateFlow()

    private val _attachedFile = MutableStateFlow<UploadedLessonFile?>(null)
    val attachedFile: StateFlow<UploadedLessonFile?> = _attachedFile.asStateFlow()

    private var attachedBitmap: Bitmap? = null

    val voiceState: StateFlow<VoicePlaybackState> = voiceEngine.state

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    val profileState: StateFlow<UiState<StudentProfile>> = repository.observeProfile()
        .map { profile ->
            if (profile != null) UiState.Success(profile) else UiState.Loading
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val episodesState: StateFlow<List<PodcastEpisode>> = repository.observeEpisodes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val flashcardsState: StateFlow<List<FlashcardItem>> = repository.observeFlashcards()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val questLogsState: StateFlow<UiState<List<QuestLog>>> = repository.observeQuestLogs()
        .map<List<QuestLog>, UiState<List<QuestLog>>> { UiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun attachUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "application/octet-stream"
                var fileName = "curriculum_file"
                var fileSize = -1L

                withContext(Dispatchers.IO) {
                    resolver.query(uri, null, null, null, null)?.use { cursor ->
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (cursor.moveToFirst()) {
                            if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                            if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                        }
                    }
                }

                val isImage = mimeType.startsWith("image/")
                val isText = mimeType.startsWith("text/") ||
                    fileName.endsWith(".txt", ignoreCase = true) ||
                    fileName.endsWith(".md", ignoreCase = true) ||
                    fileName.endsWith(".csv", ignoreCase = true) ||
                    fileName.endsWith(".json", ignoreCase = true)

                if (fileSize > MAX_INLINE_BYTES && !isImage) {
                    _notice.value = ActionNotice(
                        "File is larger than 18 MB. Please select a smaller document or split it.",
                        isError = true
                    )
                    return@launch
                }

                val loaded = withContext(Dispatchers.IO) {
                    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Could not read selected file.")

                    if (isImage) {
                        val decoded = decodeSampledBitmap(bytes, 1280)
                            ?: throw IllegalStateException("Could not decode selected image.")
                        attachedBitmap = decoded
                        val jpegOut = ByteArrayOutputStream()
                        decoded.compress(Bitmap.CompressFormat.JPEG, 85, jpegOut)
                        UploadedLessonFile(
                            fileName = fileName,
                            mimeType = "image/jpeg",
                            sizeBytes = jpegOut.size().toLong(),
                            isImage = true
                        )
                    } else if (isText) {
                        attachedBitmap = null
                        val text = bytes.toString(Charsets.UTF_8)
                        UploadedLessonFile(
                            fileName = fileName,
                            mimeType = "text/plain",
                            sizeBytes = bytes.size.toLong(),
                            extractedText = text
                        )
                    } else {
                        if (bytes.size > MAX_INLINE_BYTES) {
                            throw IllegalStateException("Document exceeds 18 MB inline limit.")
                        }
                        attachedBitmap = null
                        UploadedLessonFile(
                            fileName = fileName,
                            mimeType = mimeType,
                            sizeBytes = bytes.size.toLong(),
                            rawBytes = bytes
                        )
                    }
                }

                _attachedFile.value = loaded
                _notice.value = ActionNotice("Attached $fileName for Ms. Nova to explain!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to attach file", e)
                _notice.value = ActionNotice(
                    e.localizedMessage ?: "Could not open file.",
                    isError = true
                )
            }
        }
    }

    fun clearAttachment() {
        attachedBitmap = null
        _attachedFile.value = null
    }

    fun generateLessonPodcast(
        lessonNotesOrTopic: String,
        focusSubject: String,
        autoPlay: Boolean = true
    ) {
        val file = _attachedFile.value
        val bitmap = attachedBitmap
        if (lessonNotesOrTopic.isBlank() && file == null) {
            _aiGenState.value = AiGenState.Error("Please enter a curriculum topic, paste notes, or attach a file.")
            return
        }

        viewModelScope.launch {
            _aiGenState.value = AiGenState.Generating("Ms. Nova is reading your curriculum & crafting your podcast + critical thinking flashcards...")
            try {
                val bundle = aiTeacherService.generatePodcastAndFlashcards(
                    lessonNotesOrTopic = lessonNotesOrTopic,
                    focusSubject = focusSubject,
                    uploadedFile = file,
                    uploadedBitmap = bitmap
                )
                val savedId = repository.saveGeneratedLesson(bundle.episode, bundle.flashcards)
                val savedEpisode = bundle.episode.copy(id = savedId)

                _aiGenState.value = AiGenState.Idle
                _attachedFile.value = null
                attachedBitmap = null

                _notice.value = ActionNotice(
                    "Sample preview podcast & ${bundle.flashcards.size} flashcards ready! (+30 XP, +20 EP)"
                )

                if (autoPlay) {
                    voiceEngine.playEpisode(savedEpisode)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Podcast generation timed out", e)
                _aiGenState.value = AiGenState.Error("Lesson generation timed out. Please try a shorter excerpt or try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate podcast lesson", e)
                _aiGenState.value = AiGenState.Error(
                    e.localizedMessage ?: "Could not generate podcast. Please check connectivity and try again."
                )
            }
        }
    }

    fun askTeacherQuestion(episode: PodcastEpisode, question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _teacherQaState.value = TeacherQaState.Thinking
            try {
                val contextSummary = buildString {
                    appendLine(episode.teacherIntro)
                    episode.segments.forEach {
                        appendLine("${it.heading}: ${it.spokenScript}")
                    }
                }
                val answer = aiTeacherService.askTeacherQuestion(
                    episodeTitle = episode.title,
                    episodeContext = contextSummary,
                    question = trimmed
                )
                _teacherQaState.value = TeacherQaState.Answered(answer)
                voiceEngine.speakSingleText("Ms. Nova Answers", answer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Teacher Q&A timed out", e)
                _teacherQaState.value = TeacherQaState.Error("Ms. Nova took too long to respond. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teacher Q&A failed", e)
                _teacherQaState.value = TeacherQaState.Error(
                    e.localizedMessage ?: "Failed to get answer from Ms. Nova."
                )
            }
        }
    }

    fun clearTeacherQa() {
        _teacherQaState.value = TeacherQaState.Idle
    }

    fun dismissAiGenError() {
        _aiGenState.value = AiGenState.Idle
    }

    fun playEpisode(episode: PodcastEpisode, startIndex: Int = 0) {
        voiceEngine.playEpisode(episode, startIndex)
    }

    fun speakFlashcard(card: FlashcardItem, sideText: String) {
        voiceEngine.speakSingleText(card.lessonTitle, sideText)
    }

    fun toggleVoicePlayPause() = voiceEngine.togglePlayPause()
    fun nextVoiceSegment() = voiceEngine.nextSegment()
    fun previousVoiceSegment() = voiceEngine.previousSegment()
    fun stopVoice() = voiceEngine.stop()
    fun setVoicePace(rate: Float, label: String) = voiceEngine.setPace(rate, label)

    fun toggleFlashcardMastered(card: FlashcardItem) {
        viewModelScope.launch {
            val next = !card.mastered
            repository.setFlashcardMastered(card.id, next)
            if (next) {
                _notice.value = ActionNotice("Flashcard mastered! +15 XP & +10 EP Coins")
            }
        }
    }

    fun deleteEpisode(episodeId: Long) {
        viewModelScope.launch {
            if (voiceEngine.state.value.activeEpisodeId == episodeId) {
                voiceEngine.stop()
            }
            repository.deleteEpisode(episodeId)
            _notice.value = ActionNotice("Podcast episode removed.")
        }
    }

    fun saveAvatar(
        skin: String,
        hair: String,
        outfit: String,
        accessory: String,
        accent: String,
        expression: String
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.updateAvatar(skin, hair, outfit, accessory, accent, expression)
            _isSaving.value = false
            _notice.value = ActionNotice("3D Blocky Avatar saved to your Student ID!")
        }
    }

    fun updateStudentIdentity(displayName: String, learningTrack: String) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.updateProfileInfo(displayName, learningTrack)
            _isSaving.value = false
            _notice.value = ActionNotice("Student ID card updated!")
        }
    }

    fun completeQuest(
        zoneId: String,
        zoneTitle: String,
        score: Int,
        xpEarned: Long,
        coinsEarned: Long
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.recordQuestCompletion(zoneId, zoneTitle, score, xpEarned, coinsEarned)
            _isSaving.value = false
            _notice.value = ActionNotice("Quest complete! +$xpEarned XP & +$coinsEarned EP Coins")
        }
    }

    fun buyShopItem(item: AvatarOption, currentProfile: StudentProfile) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.purchaseItem(item)
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _notice.value = ActionNotice("Unlocked ${item.label}! Try it on in the Avatar Studio.")
                },
                onFailure = { err ->
                    _notice.value = ActionNotice(
                        err.localizedMessage ?: "Purchase failed.",
                        isError = true
                    )
                }
            )
        }
    }

    fun dismissNotice() {
        _notice.value = null
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val rawMax = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (rawMax / sample > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }
}
