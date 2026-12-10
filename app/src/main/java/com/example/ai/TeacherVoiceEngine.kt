package com.example.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.PodcastEpisode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class VoicePlaybackState(
    val isEngineReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val activeEpisodeId: Long? = null,
    val activeEpisodeTitle: String = "",
    val activeSegmentIndex: Int = 0,
    val totalSegments: Int = 0,
    val currentText: String = "",
    val speechRate: Float = 0.90f,
    val calmToneLabel: String = "Calm",
    val statusNote: String? = null
)

class TeacherVoiceEngine(context: Context) {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(VoicePlaybackState())
    val state: StateFlow<VoicePlaybackState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var queuedSegments: List<String> = emptyList()
    private var currentEpisode: PodcastEpisode? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configurePleasantVoice("en")
                attachListener()
                _state.update { it.copy(isEngineReady = true, statusNote = null) }
            } else {
                Log.w("TeacherVoice", "TextToSpeech init failed with status $status")
                _state.update {
                    it.copy(
                        isEngineReady = false,
                        statusNote = "Device voice engine unavailable; script remains readable below."
                    )
                }
            }
        }
    }

    private fun attachListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.update { it.copy(isSpeaking = true, isPaused = false) }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == null || !utteranceId.startsWith("seg_")) {
                    _state.update { it.copy(isSpeaking = false, isPaused = false) }
                    return
                }
                val idx = utteranceId.removePrefix("seg_").toIntOrNull() ?: return
                val nextIdx = idx + 1
                if (nextIdx < queuedSegments.size) {
                    speakSegmentAt(nextIdx)
                } else {
                    _state.update {
                        it.copy(
                            isSpeaking = false,
                            isPaused = false,
                            activeSegmentIndex = 0,
                            currentText = ""
                        )
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.update { it.copy(isSpeaking = false, isPaused = false) }
            }
        })
    }

    private fun containsArabic(text: String): Boolean {
        return text.any { it in '\u0600'..'\u06FF' }
    }

    private fun configurePleasantVoice(sampleText: String) {
        val engine = tts ?: return
        val isArabic = containsArabic(sampleText)
        val targetLocale = if (isArabic) Locale.forLanguageTag("ar") else Locale.US

        val result = engine.setLanguage(targetLocale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (isArabic) {
                _state.update {
                    it.copy(statusNote = "Arabic TTS voice pack not installed on device; showing readable script.")
                }
            }
            engine.setLanguage(Locale.US)
        } else {
            _state.update { it.copy(statusNote = null) }
        }

        // Prefer a calm local voice if available on the device
        try {
            val voices = engine.voices.orEmpty()
            val preferred = voices
                .filter { v ->
                    v.locale.language == targetLocale.language && !v.isNetworkConnectionRequired
                }
                .sortedBy { v ->
                    val name = v.name.lowercase()
                    when {
                        "female" in name || "sfg" in name || "iom" in name -> 0
                        "local" in name -> 1
                        else -> 2
                    }
                }
                .firstOrNull()
            if (preferred != null) {
                engine.voice = preferred
            }
        } catch (_: Exception) {
            // Keep default engine voice
        }

        // Gentle, unhurried, non-annoying cadence
        engine.setSpeechRate(_state.value.speechRate)
        engine.setPitch(0.98f)
    }

    fun setPace(rate: Float, label: String) {
        _state.update { it.copy(speechRate = rate, calmToneLabel = label) }
        tts?.setSpeechRate(rate)
        if (_state.value.isSpeaking && currentEpisode != null) {
            speakSegmentAt(_state.value.activeSegmentIndex)
        }
    }

    fun playEpisode(episode: PodcastEpisode, startIndex: Int = 0) {
        val chunks = buildList {
            if (episode.teacherIntro.isNotBlank()) {
                add(episode.teacherIntro)
            }
            episode.segments.forEach { seg ->
                add("${seg.heading}. ${seg.spokenScript}")
            }
        }
        if (chunks.isEmpty()) return

        currentEpisode = episode
        queuedSegments = chunks
        val safeStart = startIndex.coerceIn(0, chunks.lastIndex)

        _state.update {
            it.copy(
                activeEpisodeId = episode.id,
                activeEpisodeTitle = episode.title,
                totalSegments = chunks.size,
                activeSegmentIndex = safeStart,
                isPaused = false
            )
        }
        speakSegmentAt(safeStart)
    }

    fun speakSingleText(title: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        currentEpisode = null
        queuedSegments = listOf(clean)
        _state.update {
            it.copy(
                activeEpisodeId = null,
                activeEpisodeTitle = title,
                totalSegments = 1,
                activeSegmentIndex = 0,
                currentText = clean,
                isPaused = false,
                isSpeaking = true
            )
        }
        configurePleasantVoice(clean)
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "single_utterance")
    }

    private fun speakSegmentAt(index: Int) {
        val text = queuedSegments.getOrNull(index) ?: return
        configurePleasantVoice(text)
        _state.update {
            it.copy(
                activeSegmentIndex = index,
                currentText = text,
                isSpeaking = true,
                isPaused = false
            )
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "seg_$index")
    }

    fun togglePlayPause() {
        val s = _state.value
        if (s.isSpeaking) {
            tts?.stop()
            _state.update { it.copy(isSpeaking = false, isPaused = true) }
        } else if (s.isPaused && queuedSegments.isNotEmpty()) {
            speakSegmentAt(s.activeSegmentIndex)
        }
    }

    fun nextSegment() {
        val next = _state.value.activeSegmentIndex + 1
        if (next < queuedSegments.size) {
            speakSegmentAt(next)
        }
    }

    fun previousSegment() {
        val prev = (_state.value.activeSegmentIndex - 1).coerceAtLeast(0)
        if (queuedSegments.isNotEmpty()) {
            speakSegmentAt(prev)
        }
    }

    fun stop() {
        tts?.stop()
        _state.update {
            it.copy(
                isSpeaking = false,
                isPaused = false,
                currentText = ""
            )
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
