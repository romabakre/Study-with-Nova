package com.example.data

data class StudentProfile(
    val userId: String = "local_student",
    val displayName: String = "Blocky Scholar",
    val studentCode: String = "EP-202601",
    val learningTrack: String = "Eco Science",
    val xp: Long = 0L,
    val epCoins: Long = 120L,
    val questsCompleted: Long = 0L,
    val flashcardsMastered: Long = 0L,
    val avatarSkin: String = "peach",
    val avatarHair: String = "classic_cap",
    val avatarOutfit: String = "varsity_hoodie",
    val avatarAccessory: String = "none",
    val avatarAccent: String = "periwinkle",
    val avatarExpression: String = "happy",
    val ownedItems: List<String> = AvatarCatalog.defaultOwnedIds
) {
    val level: Int
        get() = ((xp / 150L).toInt() + 1).coerceAtLeast(1)

    val xpIntoLevel: Long
        get() = xp % 150L

    val xpPerLevel: Long
        get() = 150L

    val levelTitle: String
        get() = when {
            level >= 15 -> "Grand Voxel Architect"
            level >= 10 -> "Master Block Scholar"
            level >= 6 -> "Pastel Trailblazer"
            level >= 3 -> "Rising Explorer"
            else -> "Academy Cadet"
        }
}

data class QuestLog(
    val id: Long = 0L,
    val zoneId: String = "",
    val zoneTitle: String = "",
    val score: Long = 0L,
    val xpEarned: Long = 0L,
    val coinsEarned: Long = 0L,
    val createdAtMillis: Long = 0L
)

data class PodcastSegment(
    val heading: String,
    val spokenScript: String,
    val keyTakeaway: String
)

data class PodcastEpisode(
    val id: Long = 0L,
    val title: String,
    val subject: String,
    val sourceLabel: String,
    val teacherIntro: String,
    val segments: List<PodcastSegment>,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class FlashcardItem(
    val id: Long = 0L,
    val episodeId: Long = 0L,
    val subject: String,
    val lessonTitle: String,
    val question: String,
    val hint: String,
    val answer: String,
    val thinkingType: String,
    val mastered: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class UploadedLessonFile(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val extractedText: String? = null,
    val rawBytes: ByteArray? = null,
    val isImage: Boolean = false
)
