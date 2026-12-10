package com.example.data

import androidx.compose.ui.graphics.Color

data class LearningZone(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpReward: Long,
    val coinReward: Long,
    val accentColor: Color,
    val softColor: Color
)

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val funFact: String
)

data class GridCodeLevel(
    val title: String,
    val startRow: Int,
    val startCol: Int,
    val goalRow: Int,
    val goalCol: Int,
    val obstacles: Set<Pair<Int, Int>>,
    val maxSteps: Int
)

object QuestCatalog {
    val zones = listOf(
        LearningZone(
            id = "logic_blocks",
            title = "Logic Blocks",
            subtitle = "Crack number sequences & voxel geometry",
            xpReward = 85L,
            coinReward = 45L,
            accentColor = Color(0xFF5E6BFF),
            softColor = Color(0xFFE7EAFF)
        ),
        LearningZone(
            id = "word_craft",
            title = "Word Craft",
            subtitle = "Build vocabulary & spot crisp synonyms",
            xpReward = 80L,
            coinReward = 40L,
            accentColor = Color(0xFFFF6B8E),
            softColor = Color(0xFFFFE6EE)
        ),
        LearningZone(
            id = "science_quest",
            title = "Science Quest",
            subtitle = "Explore cosmos, physics & earth wonders",
            xpReward = 95L,
            coinReward = 50L,
            accentColor = Color(0xFF28C397),
            softColor = Color(0xFFDEF9F0)
        ),
        LearningZone(
            id = "code_grid",
            title = "Code Grid",
            subtitle = "Program the voxel bot to reach the star",
            xpReward = 110L,
            coinReward = 65L,
            accentColor = Color(0xFF8C67FF),
            softColor = Color(0xFFEEE8FF)
        )
    )

    fun questionsForZone(zoneId: String): List<QuizQuestion> = when (zoneId) {
        "logic_blocks" -> listOf(
            QuizQuestion(
                prompt = "What is the next block in this sequence?\n3, 6, 12, 24, ?",
                options = listOf("36", "48", "42", "30"),
                correctIndex = 1,
                funFact = "Each step doubles the previous block (24 × 2 = 48)."
            ),
            QuizQuestion(
                prompt = "A 3×3×3 voxel cube is built from mini blocks. How many mini blocks are inside?",
                options = listOf("9", "18", "27", "36"),
                correctIndex = 2,
                funFact = "Volume of a cube = 3 × 3 × 3 = 27 blocks!"
            ),
            QuizQuestion(
                prompt = "If 4 EP Coins weigh the same as 12 XP Stars, how many XP Stars equal 1 EP Coin?",
                options = listOf("2", "3", "4", "6"),
                correctIndex = 1,
                funFact = "Divide both sides by 4: 12 ÷ 4 = 3 XP Stars."
            ),
            QuizQuestion(
                prompt = "Which fraction is the largest?",
                options = listOf("3/8", "2/5", "3/4", "5/10"),
                correctIndex = 2,
                funFact = "3/4 equals 0.75, which beats 0.375, 0.40, and 0.50."
            )
        )
        "word_craft" -> listOf(
            QuizQuestion(
                prompt = "Which word is the closest synonym for 'LUMINOUS'?",
                options = listOf("Silent", "Glowing", "Heavy", "Fragile"),
                correctIndex = 1,
                funFact = "'Luminous' comes from Latin 'lumen' (light), meaning full of light or glowing."
            ),
            QuizQuestion(
                prompt = "What does the prefix 'POLY-' mean in 'polygon'?",
                options = listOf("Many", "Small", "Round", "Empty"),
                correctIndex = 0,
                funFact = "'Poly-' means many — a polygon is a shape with many angles and sides."
            ),
            QuizQuestion(
                prompt = "Choose the antonym (opposite) of 'ABUNDANT':",
                options = listOf("Plentiful", "Scarce", "Colorful", "Cheerful"),
                correctIndex = 1,
                funFact = "Abundant means overflowing; scarce means rare or in short supply."
            ),
            QuizQuestion(
                prompt = "Which sentence uses 'architect' accurately?",
                options = listOf(
                    "The architect designed a sunlit pastel library.",
                    "She architect her backpack before class.",
                    "An architect is a type of triangle.",
                    "They felt very architect after recess."
                ),
                correctIndex = 0,
                funFact = "An architect plans and designs buildings and creative spaces."
            )
        )
        else -> listOf(
            QuizQuestion(
                prompt = "Which planet in our solar system has the most prominent icy ring system?",
                options = listOf("Mars", "Venus", "Saturn", "Mercury"),
                correctIndex = 2,
                funFact = "Saturn's bright rings are made of billions of ice and rock particles!"
            ),
            QuizQuestion(
                prompt = "What gas do plants absorb from the air during photosynthesis?",
                options = listOf("Carbon dioxide", "Helium", "Neon", "Argon"),
                correctIndex = 0,
                funFact = "Plants use sunlight, water, and carbon dioxide to make glucose and oxygen."
            ),
            QuizQuestion(
                prompt = "At sea level, at what temperature does pure water freeze?",
                options = listOf("100°C", "32°C", "0°C", "-10°C"),
                correctIndex = 2,
                funFact = "0°C (32°F) is the freezing point of pure water at standard pressure."
            ),
            QuizQuestion(
                prompt = "Which force keeps our floating island and planets orbiting the Sun?",
                options = listOf("Magnetism", "Gravity", "Friction", "Static"),
                correctIndex = 1,
                funFact = "Gravity attracts objects with mass toward each other across space."
            )
        )
    }.shuffled()

    val codeGridLevels = listOf(
        GridCodeLevel(
            title = "Pastel Courtyard Path",
            startRow = 3,
            startCol = 0,
            goalRow = 0,
            goalCol = 3,
            obstacles = setOf(2 to 0, 2 to 1, 1 to 2, 0 to 1),
            maxSteps = 8
        ),
        GridCodeLevel(
            title = "Library Maze Run",
            startRow = 3,
            startCol = 1,
            goalRow = 0,
            goalCol = 2,
            obstacles = setOf(2 to 1, 2 to 2, 1 to 0, 1 to 3),
            maxSteps = 8
        ),
        GridCodeLevel(
            title = "Starlight Shortcut",
            startRow = 0,
            startCol = 0,
            goalRow = 3,
            goalCol = 3,
            obstacles = setOf(0 to 1, 1 to 1, 2 to 2, 3 to 1),
            maxSteps = 8
        )
    )
}
