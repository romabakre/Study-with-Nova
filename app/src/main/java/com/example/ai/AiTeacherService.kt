package com.example.ai

import android.graphics.Bitmap
import com.example.data.FlashcardItem
import com.example.data.PodcastEpisode
import com.example.data.PodcastSegment
import com.example.data.UploadedLessonFile
import kotlinx.coroutines.delay

data class GeneratedLessonBundle(
    val episode: PodcastEpisode,
    val flashcards: List<FlashcardItem>
)

interface AiTeacherService {
    suspend fun generatePodcastAndFlashcards(
        lessonNotesOrTopic: String,
        focusSubject: String,
        uploadedFile: UploadedLessonFile?,
        uploadedBitmap: Bitmap?
    ): GeneratedLessonBundle

    suspend fun askTeacherQuestion(
        episodeTitle: String,
        episodeContext: String,
        question: String
    ): String
}

class PlaceholderAiTeacherService : AiTeacherService {

    override suspend fun generatePodcastAndFlashcards(
        lessonNotesOrTopic: String,
        focusSubject: String,
        uploadedFile: UploadedLessonFile?,
        uploadedBitmap: Bitmap?
    ): GeneratedLessonBundle {
        delay(350)

        val cleanTopic = lessonNotesOrTopic.trim()
            .ifBlank { uploadedFile?.fileName?.substringBeforeLast('.') ?: "$focusSubject Study Guide" }
            .lineSequence()
            .firstOrNull()
            ?.take(60)
            ?.trim()
            .orEmpty()
            .ifBlank { "$focusSubject Study Guide" }

        val sourceLabel = uploadedFile?.fileName ?: "Sample Preview"
        val title = "[Sample Preview] $cleanTopic"

        val episode = PodcastEpisode(
            title = title,
            subject = focusSubject,
            sourceLabel = sourceLabel,
            teacherIntro = "Sample Preview: Welcome to Educational Place. Live Gemini AI narration requires Firebase, so here is a sample study walkthrough for $cleanTopic.",
            segments = listOf(
                PodcastSegment(
                    heading = "Core Idea in $focusSubject",
                    spokenScript = "In this sample preview for $cleanTopic, focus on how the main parts interact step by step. Notice what changes first, what causes the change, and what pattern repeats across examples.",
                    keyTakeaway = "Sample takeaway: Connect cause and effect in $cleanTopic."
                ),
                PodcastSegment(
                    heading = "Applying $cleanTopic",
                    spokenScript = "Ask yourself how $cleanTopic shows up in everyday life or experiments. Testing a prediction against real observations is the heart of critical thinking.",
                    keyTakeaway = "Sample takeaway: Test ideas with real-world examples."
                )
            )
        )

        val flashcards = listOf(
            FlashcardItem(
                subject = focusSubject,
                lessonTitle = title,
                question = "[Sample] Why is understanding the main mechanism in \"$cleanTopic\" more useful than memorizing a single definition?",
                hint = "Think about how mechanisms help you predict new situations.",
                answer = "Sample Answer (Firebase required for live AI): Knowing how a system works lets you explain unfamiliar problems and predict outcomes instead of recalling isolated facts.",
                thinkingType = "Why & Cause"
            ),
            FlashcardItem(
                subject = focusSubject,
                lessonTitle = title,
                question = "[Sample] What if a key condition in \"$cleanTopic\" doubled or disappeared completely?",
                hint = "Trace what depends on that condition first.",
                answer = "Sample Answer (Firebase required for live AI): Changing a core variable shifts the entire balance of the system, helping identify which factor drives the result.",
                thinkingType = "What If?"
            ),
            FlashcardItem(
                subject = focusSubject,
                lessonTitle = title,
                question = "[Sample] Where can you observe an example of \"$cleanTopic\" outside of a textbook?",
                hint = "Look at everyday tools, nature, or daily routines.",
                answer = "Sample Answer (Firebase required for live AI): Linking $focusSubject concepts to everyday phenomena makes patterns easier to spot and remember.",
                thinkingType = "Real-World Link"
            )
        )

        return GeneratedLessonBundle(episode = episode, flashcards = flashcards)
    }

    override suspend fun askTeacherQuestion(
        episodeTitle: String,
        episodeContext: String,
        question: String
    ): String {
        delay(250)
        return "Sample Preview Reply: Great question about \"$episodeTitle\"! Live Gemini AI responses from Ms. Nova require Firebase. Connect Firebase to get tailored explanations for: \"${question.trim()}\"."
    }
}
