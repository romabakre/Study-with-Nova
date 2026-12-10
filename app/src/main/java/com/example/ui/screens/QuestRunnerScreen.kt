package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LearningZone
import com.example.data.QuestCatalog
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.PeriwinklePrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuestRunnerScreen(
    zone: LearningZone,
    onExit: () -> Unit,
    onQuestCompleted: (score: Int, xpEarned: Long, coinsEarned: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExit)

    if (zone.id == "code_grid") {
        CodeGridQuest(
            zone = zone,
            onExit = onExit,
            onQuestCompleted = onQuestCompleted,
            modifier = modifier
        )
    } else {
        QuizQuest(
            zone = zone,
            onExit = onExit,
            onQuestCompleted = onQuestCompleted,
            modifier = modifier
        )
    }
}

@Composable
private fun QuizQuest(
    zone: LearningZone,
    onExit: () -> Unit,
    onQuestCompleted: (score: Int, xpEarned: Long, coinsEarned: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember(zone.id) { QuestCatalog.questionsForZone(zone.id) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit, modifier = Modifier.testTag("quest_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to World")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(zone.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = if (finished) "Quest Summary" else "Challenge ${currentIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = zone.softColor
            ) {
                Text(
                    text = "+${zone.xpReward} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = zone.accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = {
                if (finished) 1f else (currentIndex + if (selectedOption != null) 1 else 0).toFloat() / questions.size
            },
            color = zone.accentColor,
            trackColor = zone.softColor,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
        )

        if (!finished) {
            val question = questions[currentIndex]
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            question.options.forEachIndexed { idx, optionText ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == question.correctIndex
                val revealed = selectedOption != null

                val cardBg = when {
                    revealed && isCorrect -> MintSecondary.copy(alpha = 0.16f)
                    revealed && isSelected && !isCorrect -> CoralTertiary.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderCol = when {
                    revealed && isCorrect -> MintSecondary
                    revealed && isSelected && !isCorrect -> CoralTertiary
                    else -> MaterialTheme.colorScheme.outline
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(if (revealed && (isCorrect || isSelected)) 2.dp else 1.5.dp, borderCol),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !revealed) {
                            selectedOption = idx
                            if (idx == question.correctIndex) {
                                correctCount++
                            }
                        }
                        .testTag("quiz_option_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(borderCol.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${'A' + idx}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (revealed && isCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = MintSecondary)
                        } else if (revealed && isSelected && !isCorrect) {
                            Icon(Icons.Rounded.Close, contentDescription = "Incorrect", tint = CoralTertiary)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedOption != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = zone.softColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = question.funFact,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Button(
                        onClick = {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex++
                                selectedOption = null
                            } else {
                                finished = true
                                val scorePct = ((correctCount.toFloat() / questions.size) * 100).toInt()
                                val xp = ((zone.xpReward * correctCount) / questions.size).coerceAtLeast(25L)
                                val coins = ((zone.coinReward * correctCount) / questions.size).coerceAtLeast(15L)
                                onQuestCompleted(scorePct, xp, coins)
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            text = if (currentIndex + 1 < questions.size) "Next Block" else "Claim Rewards",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        } else {
            val scorePct = ((correctCount.toFloat() / questions.size) * 100).toInt()
            val xp = ((zone.xpReward * correctCount) / questions.size).coerceAtLeast(25L)
            val coins = ((zone.coinReward * correctCount) / questions.size).coerceAtLeast(15L)
            QuestCompleteCard(
                zone = zone,
                scorePct = scorePct,
                xpEarned = xp,
                coinsEarned = coins,
                summary = "You solved $correctCount out of ${questions.size} challenges!",
                onReturn = onExit
            )
        }
    }
}

private enum class MoveDir(val label: String, val dr: Int, val dc: Int) {
    UP("Up", -1, 0),
    RIGHT("Right", 0, 1),
    DOWN("Down", 1, 0),
    LEFT("Left", 0, -1)
}

@Composable
private fun CodeGridQuest(
    zone: LearningZone,
    onExit: () -> Unit,
    onQuestCompleted: (score: Int, xpEarned: Long, coinsEarned: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val level = remember { QuestCatalog.codeGridLevels.random() }
    val program = remember { mutableStateListOf<MoveDir>() }
    var botRow by remember(level) { mutableIntStateOf(level.startRow) }
    var botCol by remember(level) { mutableIntStateOf(level.startCol) }
    var isRunning by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Queue blocks to guide the Voxel Bot to the Golden Star!") }
    var solved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit, modifier = Modifier.testTag("code_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to World")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${zone.title}: ${level.title}", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Max ${level.maxSteps} command blocks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (solved) {
            QuestCompleteCard(
                zone = zone,
                scorePct = 100,
                xpEarned = zone.xpReward,
                coinsEarned = zone.coinReward,
                summary = "Your block program navigated the maze in ${program.size} steps!",
                onReturn = onExit
            )
        } else {
            // 4x4 Interactive Grid
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0..3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0..3) {
                                val isBot = r == botRow && c == botCol
                                val isGoal = r == level.goalRow && c == level.goalCol
                                val isObstacle = level.obstacles.contains(r to c)

                                val tileColor = when {
                                    isBot -> PeriwinklePrimary
                                    isGoal -> ButterGold.copy(alpha = 0.28f)
                                    isObstacle -> CoralTertiary.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tileColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isBot -> Icon(
                                            Icons.Rounded.SmartToy,
                                            contentDescription = "Voxel Bot",
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        isGoal -> Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = "Goal Star",
                                            tint = ButterGold,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        isObstacle -> Icon(
                                            Icons.Rounded.Warning,
                                            contentDescription = "Blocked Tile",
                                            tint = CoralTertiary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = zone.softColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Program Queue
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Program Queue (${program.size}/${level.maxSteps})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (program.isEmpty()) {
                        Text(
                            text = "Tap arrow blocks below to add moves.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            program.forEach { dir ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = when (dir) {
                                            MoveDir.UP -> Icons.Rounded.ArrowUpward
                                            MoveDir.RIGHT -> Icons.AutoMirrored.Rounded.ArrowForward
                                            MoveDir.DOWN -> Icons.Rounded.ArrowDownward
                                            MoveDir.LEFT -> Icons.AutoMirrored.Rounded.ArrowBack
                                        },
                                        contentDescription = dir.label,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Direction Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MoveDir.entries.forEach { dir ->
                    OutlinedButton(
                        onClick = {
                            if (!isRunning && program.size < level.maxSteps) {
                                program.add(dir)
                            }
                        },
                        enabled = !isRunning && program.size < level.maxSteps,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("code_dir_${dir.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = when (dir) {
                                MoveDir.UP -> Icons.Rounded.ArrowUpward
                                MoveDir.RIGHT -> Icons.AutoMirrored.Rounded.ArrowForward
                                MoveDir.DOWN -> Icons.Rounded.ArrowDownward
                                MoveDir.LEFT -> Icons.AutoMirrored.Rounded.ArrowBack
                            },
                            contentDescription = dir.label
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isRunning && program.isNotEmpty()) {
                            program.removeAt(program.lastIndex)
                        }
                    },
                    enabled = !isRunning && program.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("code_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Undo step")
                }

                OutlinedButton(
                    onClick = {
                        if (!isRunning) {
                            program.clear()
                            botRow = level.startRow
                            botCol = level.startCol
                            statusMessage = "Reset! Build a new path to the star."
                        }
                    },
                    enabled = !isRunning,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("code_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset")
                }

                Button(
                    onClick = {
                        if (program.isEmpty() || isRunning) return@Button
                        scope.launch {
                            isRunning = true
                            botRow = level.startRow
                            botCol = level.startCol
                            statusMessage = "Running block program..."
                            var crashed = false
                            for (step in program.toList()) {
                                delay(320)
                                val nextR = botRow + step.dr
                                val nextC = botCol + step.dc
                                if (nextR !in 0..3 || nextC !in 0..3 || level.obstacles.contains(nextR to nextC)) {
                                    statusMessage = "Bonk! Hit an obstacle or wall. Reset or undo to adjust!"
                                    crashed = true
                                    break
                                }
                                botRow = nextR
                                botCol = nextC
                                if (botRow == level.goalRow && botCol == level.goalCol) {
                                    delay(250)
                                    solved = true
                                    onQuestCompleted(100, zone.xpReward, zone.coinReward)
                                    break
                                }
                            }
                            if (!solved && !crashed) {
                                statusMessage = "Almost there! Add more moves to reach the star."
                            }
                            isRunning = false
                        }
                    },
                    enabled = !isRunning && program.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("code_run_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Run Program", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun QuestCompleteCard(
    zone: LearningZone,
    scorePct: Int,
    xpEarned: Long,
    coinsEarned: Long,
    summary: String,
    onReturn: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(2.dp, MintSecondary),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MintSecondary.copy(alpha = 0.16f),
                modifier = Modifier.size(68.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Quest Complete",
                    tint = ButterGold,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Text(
                text = "Quest Cleared!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(16.dp), color = zone.softColor) {
                    Text(
                        text = "$scorePct% Score",
                        style = MaterialTheme.typography.titleSmall,
                        color = zone.accentColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFE8DFFF)) {
                    Text(
                        text = "+$xpEarned XP",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF6A45E6),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFFFF3D6)) {
                    Text(
                        text = "+$coinsEarned EP",
                        style = MaterialTheme.typography.titleSmall,
                        color = ButterGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onReturn,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quest_done_button")
            ) {
                Text("Back to Educational World", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
