package com.example.data

import com.example.data.local.EducationalDao
import com.example.data.local.FlashcardEntity
import com.example.data.local.PodcastEpisodeEntity
import com.example.data.local.QuestLogEntity
import com.example.data.local.StudentProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class StudentRepository(private val dao: EducationalDao) {

    fun observeProfile(): Flow<StudentProfile?> = dao.observeProfile().map { it?.toDomain() }

    fun observeEpisodes(): Flow<List<PodcastEpisode>> = dao.observeEpisodes().map { list ->
        list.map { it.toDomain() }
    }

    fun observeFlashcards(): Flow<List<FlashcardItem>> = dao.observeFlashcards().map { list ->
        list.map { it.toDomain() }
    }

    fun observeQuestLogs(): Flow<List<QuestLog>> = dao.observeQuestLogs().map { list ->
        list.map {
            QuestLog(
                id = it.id,
                zoneId = it.zoneId,
                zoneTitle = it.zoneTitle,
                score = it.score,
                xpEarned = it.xpEarned,
                coinsEarned = it.coinsEarned,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            val codeNum = Random.nextInt(100000, 999999)
            dao.upsertProfile(
                StudentProfileEntity(
                    id = 1,
                    displayName = "Blocky Scholar",
                    studentCode = "EP-$codeNum",
                    learningTrack = "Eco Science",
                    xp = 40L,
                    epCoins = 120L,
                    questsCompleted = 0L,
                    flashcardsMastered = 0L,
                    avatarSkin = "peach",
                    avatarHair = "classic_cap",
                    avatarOutfit = "varsity_hoodie",
                    avatarAccessory = "none",
                    avatarAccent = "periwinkle",
                    avatarExpression = "happy",
                    ownedItemsCsv = AvatarCatalog.defaultOwnedIds.joinToString(",")
                )
            )
        }

        if (dao.countEpisodes() == 0) {
            val starterId = dao.insertEpisode(
                PodcastEpisodeEntity(
                    title = "How Sunlight Powers Every Leaf (Photosynthesis)",
                    subject = "Science",
                    sourceLabel = "Starter Science Lesson",
                    teacherIntro = "Welcome to Educational Place. I am Ms. Nova, your AI study guide. Let us explore how green leaves turn quiet morning sunlight into living energy.",
                    segmentsJson = serializeSegments(
                        listOf(
                            PodcastSegment(
                                heading = "The Leaf Solar Factory",
                                spokenScript = "Inside every green leaf sit tiny workshops called chloroplasts. They catch sunlight gently, like solar panels on a pastel rooftop, and use that energy to split water molecules drawn up from the roots.",
                                keyTakeaway = "Chloroplasts capture light energy to begin photosynthesis."
                            ),
                            PodcastSegment(
                                heading = "Air, Water, and Sugar",
                                spokenScript = "Next, the leaf breathes in carbon dioxide through microscopic doors called stomata. Combining carbon, hydrogen, and oxygen, the plant builds glucose for food and releases fresh oxygen back into the sky for us.",
                                keyTakeaway = "Plants convert CO2 + water + light into glucose and oxygen."
                            )
                        )
                    )
                )
            )
            if (dao.countFlashcards() == 0) {
                dao.insertFlashcards(
                    listOf(
                        FlashcardEntity(
                            episodeId = starterId,
                            subject = "Science",
                            lessonTitle = "Photosynthesis",
                            question = "If a healthy plant is placed in a sealed glass jar in bright sunlight, why can it survive longer than in a dark closet?",
                            hint = "Think about what gas the plant produces when light hits its leaves.",
                            answer = "In sunlight, photosynthesis produces oxygen and glucose, recycling carbon dioxide inside the jar. In the dark, photosynthesis stops and the plant only respires.",
                            thinkingType = "Why & Cause"
                        ),
                        FlashcardEntity(
                            episodeId = starterId,
                            subject = "Science",
                            lessonTitle = "Photosynthesis",
                            question = "Why do desert cacti keep their stomata closed during the hot afternoon and open them only at cool night?",
                            hint = "Compare water loss vs. gas exchange under desert heat.",
                            answer = "Opening stomata in midday heat would cause rapid water evaporation. Opening them at night lets cacti store CO2 safely while conserving precious water.",
                            thinkingType = "Real-World Link"
                        ),
                        FlashcardEntity(
                            episodeId = starterId,
                            subject = "Science",
                            lessonTitle = "Gravity & Orbits",
                            question = "If Earth's gravity suddenly vanished for one second, what path would the Moon follow?",
                            hint = "Remember Newton's first law of motion about straight-line inertia.",
                            answer = "Without gravity pulling it inward, the Moon would fly off in a straight line tangent to its orbit rather than spiraling outward.",
                            thinkingType = "What If?"
                        )
                    )
                )
            }
        }
    }

    suspend fun updateProfileInfo(displayName: String, learningTrack: String): Result<Unit> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val cleanName = displayName.trim().ifBlank { "Blocky Scholar" }.take(40)
        val cleanTrack = learningTrack.trim().ifBlank { "Eco Science" }.take(30)
        dao.upsertProfile(current.copy(displayName = cleanName, learningTrack = cleanTrack))
        return Result.success(Unit)
    }

    suspend fun updateAvatar(
        skin: String,
        hair: String,
        outfit: String,
        accessory: String,
        accent: String,
        expression: String
    ): Result<Unit> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.upsertProfile(
            current.copy(
                avatarSkin = skin,
                avatarHair = hair,
                avatarOutfit = outfit,
                avatarAccessory = accessory,
                avatarAccent = accent,
                avatarExpression = expression
            )
        )
        return Result.success(Unit)
    }

    suspend fun recordQuestCompletion(
        zoneId: String,
        zoneTitle: String,
        score: Int,
        xpEarned: Long,
        coinsEarned: Long
    ): Result<Unit> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.insertQuestLog(
            QuestLogEntity(
                zoneId = zoneId,
                zoneTitle = zoneTitle,
                score = score.toLong(),
                xpEarned = xpEarned,
                coinsEarned = coinsEarned
            )
        )
        dao.upsertProfile(
            current.copy(
                xp = current.xp + xpEarned,
                epCoins = current.epCoins + coinsEarned,
                questsCompleted = current.questsCompleted + 1L
            )
        )
        return Result.success(Unit)
    }

    suspend fun purchaseItem(item: AvatarOption): Result<Unit> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val owned = current.ownedItemsCsv.split(",").filter { it.isNotBlank() }
        if (owned.contains(item.id)) {
            return Result.failure(IllegalStateException("${item.label} is already unlocked!"))
        }
        if (current.epCoins < item.price) {
            return Result.failure(IllegalStateException("Need ${item.price - current.epCoins} more EP Coins!"))
        }
        val updatedOwned = (owned + item.id).distinct().joinToString(",")
        dao.upsertProfile(
            current.copy(
                epCoins = current.epCoins - item.price,
                ownedItemsCsv = updatedOwned
            )
        )
        return Result.success(Unit)
    }

    suspend fun saveGeneratedLesson(
        episode: PodcastEpisode,
        flashcards: List<FlashcardItem>
    ): Long {
        val episodeId = dao.insertEpisode(
            PodcastEpisodeEntity(
                title = episode.title,
                subject = episode.subject,
                sourceLabel = episode.sourceLabel,
                teacherIntro = episode.teacherIntro,
                segmentsJson = serializeSegments(episode.segments),
                createdAtMillis = episode.createdAtMillis
            )
        )
        if (flashcards.isNotEmpty()) {
            dao.insertFlashcards(
                flashcards.map {
                    FlashcardEntity(
                        episodeId = episodeId,
                        subject = it.subject,
                        lessonTitle = episode.title,
                        question = it.question,
                        hint = it.hint,
                        answer = it.answer,
                        thinkingType = it.thinkingType,
                        mastered = false
                    )
                }
            )
        }
        val current = dao.getProfileOnce()
        if (current != null) {
            dao.upsertProfile(
                current.copy(
                    xp = current.xp + 30L,
                    epCoins = current.epCoins + 20L
                )
            )
        }
        return episodeId
    }

    suspend fun setFlashcardMastered(cardId: Long, mastered: Boolean) {
        dao.setFlashcardMastered(cardId, mastered)
        if (mastered) {
            val current = dao.getProfileOnce()
            if (current != null) {
                dao.upsertProfile(
                    current.copy(
                        xp = current.xp + 15L,
                        epCoins = current.epCoins + 10L,
                        flashcardsMastered = current.flashcardsMastered + 1L
                    )
                )
            }
        }
    }

    suspend fun deleteEpisode(episodeId: Long) {
        dao.deleteEpisode(episodeId)
    }

    suspend fun deleteFlashcard(cardId: Long) {
        dao.deleteFlashcard(cardId)
    }

    private fun StudentProfileEntity.toDomain(): StudentProfile {
        val owned = ownedItemsCsv.split(",").filter { it.isNotBlank() }
        return StudentProfile(
            userId = "local_student",
            displayName = displayName,
            studentCode = studentCode,
            learningTrack = learningTrack,
            xp = xp,
            epCoins = epCoins,
            questsCompleted = questsCompleted,
            flashcardsMastered = flashcardsMastered,
            avatarSkin = avatarSkin,
            avatarHair = avatarHair,
            avatarOutfit = avatarOutfit,
            avatarAccessory = avatarAccessory,
            avatarAccent = avatarAccent,
            avatarExpression = avatarExpression,
            ownedItems = if (owned.isEmpty()) AvatarCatalog.defaultOwnedIds else owned
        )
    }

    private fun PodcastEpisodeEntity.toDomain(): PodcastEpisode {
        return PodcastEpisode(
            id = id,
            title = title,
            subject = subject,
            sourceLabel = sourceLabel,
            teacherIntro = teacherIntro,
            segments = deserializeSegments(segmentsJson),
            createdAtMillis = createdAtMillis
        )
    }

    private fun FlashcardEntity.toDomain(): FlashcardItem {
        return FlashcardItem(
            id = id,
            episodeId = episodeId,
            subject = subject,
            lessonTitle = lessonTitle,
            question = question,
            hint = hint,
            answer = answer,
            thinkingType = thinkingType,
            mastered = mastered,
            createdAtMillis = createdAtMillis
        )
    }

    private fun serializeSegments(segments: List<PodcastSegment>): String {
        val arr = JSONArray()
        segments.forEach { seg ->
            arr.put(
                JSONObject().apply {
                    put("heading", seg.heading)
                    put("spokenScript", seg.spokenScript)
                    put("keyTakeaway", seg.keyTakeaway)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializeSegments(json: String): List<PodcastEpisodeSegmentAlias> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                PodcastSegment(
                    heading = obj.optString("heading", "Part ${i + 1}"),
                    spokenScript = obj.optString("spokenScript", ""),
                    keyTakeaway = obj.optString("keyTakeaway", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

private typealias PodcastEpisodeSegmentAlias = PodcastSegment
