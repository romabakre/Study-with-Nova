package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.VoicePlaybackState
import com.example.data.PodcastEpisode
import com.example.data.UploadedLessonFile
import com.example.ui.AiGenState
import com.example.ui.TeacherQaState
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.LilacXp
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.PastelLavenderTint
import com.example.ui.theme.PastelMintTint
import com.example.ui.theme.PeriwinklePrimary

private val SUBJECT_OPTIONS = listOf("Science", "Math & Logic", "Language", "Social Studies", "General")

private val SCIENCE_STARTERS = listOf(
    "Photosynthesis & Leaf Energy",
    "Gravity & Planetary Orbits",
    "States of Matter & Molecules",
    "Human Circulatory System"
)

@Composable
fun PodcastStudioScreen(
    episodes: List<PodcastEpisode>,
    attachedFile: UploadedLessonFile?,
    aiGenState: AiGenState,
    teacherQaState: TeacherQaState,
    voiceState: VoicePlaybackState,
    onAttachUri: (Uri) -> Unit,
    onClearAttachment: () -> Unit,
    onGenerateLesson: (notes: String, subject: String) -> Unit,
    onDismissError: () -> Unit,
    onPlayEpisode: (PodcastEpisode, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextSegment: () -> Unit,
    onPrevSegment: () -> Unit,
    onStopVoice: () -> Unit,
    onSetPace: (Float, String) -> Unit,
    onAskTeacher: (PodcastEpisode, String) -> Unit,
    onClearQa: () -> Unit,
    onDeleteEpisode: (Long) -> Unit,
    onOpenFlashcards: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var lessonNotes by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("Science") }
    var expandedEpisodeId by remember(episodes) { mutableStateOf(episodes.firstOrNull()?.id) }
    var questionText by remember { mutableStateOf("") }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onAttachUri(uri)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAttachUri(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Teacher Calm Voice Card
        Card(
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, PeriwinklePrimary.copy(alpha = 0.35f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(PastelLavenderTint, PastelMintTint.copy(alpha = 0.7f))
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(PeriwinklePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (voiceState.isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                            contentDescription = "AI Teacher Voice",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ms. Nova • AI Study Teacher",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when {
                                voiceState.isSpeaking -> "Speaking calmly: ${voiceState.activeEpisodeTitle}"
                                voiceState.isPaused -> "Paused: ${voiceState.activeEpisodeTitle}"
                                else -> "Soft, unhurried voice narration • Ready"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Voice Pace Selector (keeps voice calm and pleasant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voice Pace:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(
                        Triple(0.82f, "Gentle", "gentle"),
                        Triple(0.90f, "Calm", "calm"),
                        Triple(1.02f, "Brisk", "brisk")
                    ).forEach { (rate, label, tag) ->
                        FilterChip(
                            selected = voiceState.calmToneLabel == label,
                            onClick = { onSetPace(rate, label) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("voice_pace_$tag")
                        )
                    }
                }

                // Active Playback Controls
                AnimatedVisibility(visible = voiceState.isSpeaking || voiceState.isPaused) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (voiceState.currentText.isNotBlank()) {
                                Text(
                                    text = voiceState.currentText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Part ${voiceState.activeSegmentIndex + 1} / ${voiceState.totalSegments.coerceAtLeast(1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = onPrevSegment) {
                                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous part")
                                    }
                                    IconButton(
                                        onClick = onTogglePlayPause,
                                        modifier = Modifier.testTag("voice_play_pause_button")
                                    ) {
                                        Icon(
                                            imageVector = if (voiceState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (voiceState.isSpeaking) "Pause" else "Resume",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = onNextSegment) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next part")
                                    }
                                    IconButton(
                                        onClick = onStopVoice,
                                        modifier = Modifier.testTag("voice_stop_button")
                                    ) {
                                        Icon(Icons.Rounded.Stop, contentDescription = "Stop voice")
                                    }
                                }
                            }
                        }
                    }
                }

                if (!voiceState.statusNote.isNullOrBlank()) {
                    Text(
                        text = voiceState.statusNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Curriculum -> Podcast & Flashcards Converter Card
        Card(
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Turn Curriculum Into Podcast",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Text(
                    text = "Paste your lesson, pick a Science topic, or upload any study file (PDF, TXT, or page photo) to generate a calm voice podcast and Critical Thinking flashcards.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PastelLavenderTint,
                    border = BorderStroke(1.dp, PeriwinklePrimary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_firebase_notice_podcast")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = PeriwinklePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Sample Preview Mode: Live Gemini AI lesson generation and Q&A require Firebase.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Subject Focus Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUBJECT_OPTIONS.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            leadingIcon = if (subj == "Science") {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Science,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            label = { Text(subj) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (subj == "Science") MintSecondary else MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("subject_chip_${subj.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // Quick Science Topic Starters when Science is active
                AnimatedVisibility(visible = selectedSubject == "Science") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Quick Science Lessons (Tap to fill):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MintSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SCIENCE_STARTERS.forEach { starter ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MintSecondary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, MintSecondary.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { lessonNotes = starter }
                                ) {
                                    Text(
                                        text = starter,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = lessonNotes,
                    onValueChange = { lessonNotes = it },
                    label = { Text("Lesson topic or curriculum text (Arabic or English)") },
                    placeholder = { Text("e.g., Explain Newton's laws or paste a chapter summary...") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_notes_input")
                )

                // Zero-Permission File Upload Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            documentPickerLauncher.launch(
                                arrayOf("application/pdf", "text/*", "application/*")
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("attach_file_button")
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add File", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("attach_photo_button")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Page Photo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                if (attachedFile != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (attachedFile.isImage) Icons.Rounded.Image else Icons.Rounded.AttachFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attachedFile.fileName,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${(attachedFile.sizeBytes / 1024).coerceAtLeast(1)} KB ready for AI Teacher",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(onClick = onClearAttachment) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove file")
                            }
                        }
                    }
                }

                if (aiGenState is AiGenState.Error) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = aiGenState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onDismissError) {
                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss")
                            }
                        }
                    }
                }

                val isGenerating = aiGenState is AiGenState.Generating
                Button(
                    onClick = { onGenerateLesson(lessonNotes, selectedSubject) },
                    enabled = !isGenerating && (lessonNotes.isNotBlank() || attachedFile != null),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_podcast_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Ms. Nova is crafting podcast...", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Convert to Podcast & Flashcards", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Podcast Library Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your Podcast Episodes (${episodes.size})",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedButton(
                onClick = onOpenFlashcards,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("open_flashcards_shortcut")
            ) {
                Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Flashcards")
            }
        }

        episodes.forEach { episode ->
            val isExpanded = expandedEpisodeId == episode.id
            val isPlayingThis = voiceState.activeEpisodeId == episode.id && voiceState.isSpeaking

            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    if (isPlayingThis) 2.dp else 1.5.dp,
                    if (isPlayingThis) PeriwinklePrimary else MaterialTheme.colorScheme.outline
                ),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedEpisodeId = if (isExpanded) null else episode.id
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (episode.subject == "Science") MintSecondary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(
                                imageVector = if (episode.subject == "Science") Icons.Rounded.Science else Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = if (episode.subject == "Science") MintSecondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp).size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${episode.subject} • ${episode.sourceLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = episode.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                if (isPlayingThis) onTogglePlayPause() else onPlayEpisode(episode, 0)
                            },
                            modifier = Modifier.testTag("play_episode_${episode.id}")
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Listen to episode",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (episode.teacherIntro.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PastelLavenderTint
                                ) {
                                    Text(
                                        text = episode.teacherIntro,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            episode.segments.forEachIndexed { idx, seg ->
                                val activeSeg = voiceState.activeEpisodeId == episode.id &&
                                    voiceState.isSpeaking &&
                                    voiceState.activeSegmentIndex == (idx + if (episode.teacherIntro.isNotBlank()) 1 else 0)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (activeSeg) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = if (activeSeg) BorderStroke(1.5.dp, PeriwinklePrimary) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            val offset = if (episode.teacherIntro.isNotBlank()) 1 else 0
                                            onPlayEpisode(episode, idx + offset)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "${idx + 1}. ${seg.heading}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = seg.spokenScript,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (seg.keyTakeaway.isNotBlank()) {
                                            Text(
                                                text = "Takeaway: ${seg.keyTakeaway}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MintSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            // Ask Ms. Nova Follow-Up Q&A inside the episode
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Ask Ms. Nova about this lesson:",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = questionText,
                                        onValueChange = { questionText = it },
                                        placeholder = { Text("Ask a question...") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (questionText.isNotBlank()) {
                                                onAskTeacher(episode, questionText)
                                                questionText = ""
                                            }
                                        },
                                        enabled = teacherQaState !is TeacherQaState.Thinking && questionText.isNotBlank()
                                    ) {
                                        if (teacherQaState is TeacherQaState.Thinking) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Ask Ms. Nova")
                                        }
                                    }
                                }

                                when (teacherQaState) {
                                    is TeacherQaState.Answered -> {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = PastelMintTint
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.Top) {
                                                    Text(
                                                        text = teacherQaState.answer,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(onClick = onClearQa, modifier = Modifier.size(24.dp)) {
                                                        Icon(Icons.Rounded.Close, contentDescription = "Close answer", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Text(
                                                    text = "Note: Live AI answers require Firebase.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    is TeacherQaState.Error -> {
                                        Text(
                                            text = teacherQaState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CoralTertiary
                                        )
                                    }
                                    else -> Unit
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = { onDeleteEpisode(episode.id) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralTertiary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Delete Episode")
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
