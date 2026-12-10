package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.PlaceholderAiTeacherService
import com.example.ai.TeacherVoiceEngine
import com.example.data.LearningZone
import com.example.data.StudentRepository
import com.example.data.local.AppDatabase
import com.example.ui.StudentViewModel
import com.example.ui.UiState
import com.example.ui.screens.AvatarStudioScreen
import com.example.ui.screens.BoutiqueShopScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.PodcastStudioScreen
import com.example.ui.screens.QuestRunnerScreen
import com.example.ui.screens.StudentIdScreen
import com.example.ui.screens.WorldHubScreen
import com.example.ui.theme.ButterGold
import com.example.ui.theme.EducationalPlaceTheme
import com.example.ui.theme.LilacXp
import com.example.ui.theme.PastelLavenderTint

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    WORLD("World", Icons.Rounded.Explore, Icons.Outlined.Explore),
    PODCAST("Podcast", Icons.Rounded.Headphones, Icons.Outlined.Headphones),
    CARDS("Cards", Icons.Rounded.Psychology, Icons.Outlined.Psychology),
    AVATAR("Avatar", Icons.Rounded.ViewInAr, Icons.Outlined.ViewInAr),
    ID("ID", Icons.Rounded.Badge, Icons.Outlined.Badge)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            EducationalPlaceTheme {
                EducationalWorldShell()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EducationalWorldShell() {
    val context = LocalContext.current

    val viewModel: StudentViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = AppDatabase.getInstance(app)
                StudentViewModel(
                    repository = StudentRepository(db.educationalDao()),
                    aiTeacherService = PlaceholderAiTeacherService(),
                    voiceEngine = TeacherVoiceEngine(app)
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val episodes by viewModel.episodesState.collectAsStateWithLifecycle()
    val flashcards by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val questLogsState by viewModel.questLogsState.collectAsStateWithLifecycle()
    val attachedFile by viewModel.attachedFile.collectAsStateWithLifecycle()
    val aiGenState by viewModel.aiGenState.collectAsStateWithLifecycle()
    val teacherQaState by viewModel.teacherQaState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.WORLD) }
    var showBoutiqueInAvatar by remember { mutableStateOf(false) }
    var activeQuest by remember { mutableStateOf<LearningZone?>(null) }

    BackHandler(enabled = activeQuest != null || currentTab != AppTab.WORLD || showBoutiqueInAvatar) {
        when {
            activeQuest != null -> activeQuest = null
            showBoutiqueInAvatar -> showBoutiqueInAvatar = false
            currentTab != AppTab.WORLD -> currentTab = AppTab.WORLD
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(notice) {
        val currentNotice = notice
        if (currentNotice != null) {
            snackbarHostState.showSnackbar(currentNotice.message)
            viewModel.dismissNotice()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (activeQuest == null) {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        actions = {
                            val loaded = (profileState as? UiState.Success)?.data
                            if (loaded != null) {
                                Row(
                                    modifier = Modifier.padding(end = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFE8DFFF)
                                    ) {
                                        Text(
                                            text = "LV ${loaded.level}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = LilacXp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFFFF3D6)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MonetizationOn,
                                                contentDescription = null,
                                                tint = ButterGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${loaded.epCoins}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF9C5E00)
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen && activeQuest == null) {
                    Column {
                        AnimatedVisibility(
                            visible = (voiceState.isSpeaking || voiceState.isPaused) && currentTab != AppTab.PODCAST
                        ) {
                            Surface(
                                color = PastelLavenderTint,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = voiceState.activeEpisodeTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.toggleVoicePlayPause() },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (voiceState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (voiceState.isSpeaking) "Pause" else "Resume",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.stopVoice() },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = "Stop"
                                        )
                                    }
                                }
                            }
                        }

                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        if (tab != AppTab.AVATAR) showBoutiqueInAvatar = false
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen && activeQuest == null) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    if (tab != AppTab.AVATAR) showBoutiqueInAvatar = false
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                        when (val state = profileState) {
                            UiState.Loading -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Opening Educational Place...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 12.dp)
                                    )
                                }
                            }
                            is UiState.Error -> Unit
                            is UiState.Success -> {
                                val profile = state.data
                                val quest = activeQuest
                                if (quest != null) {
                                    QuestRunnerScreen(
                                        zone = quest,
                                        onExit = { activeQuest = null },
                                        onQuestCompleted = { score, xp, coins ->
                                            viewModel.completeQuest(
                                                zoneId = quest.id,
                                                zoneTitle = quest.title,
                                                score = score,
                                                xpEarned = xp,
                                                coinsEarned = coins
                                            )
                                        }
                                    )
                                } else {
                                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                                        when (tab) {
                                            AppTab.WORLD -> WorldHubScreen(
                                                profile = profile,
                                                episodeCount = episodes.size,
                                                flashcardCount = flashcards.size,
                                                questLogsState = questLogsState,
                                                onStartQuest = { zone -> activeQuest = zone },
                                                onOpenStudio = {
                                                    showBoutiqueInAvatar = false
                                                    currentTab = AppTab.AVATAR
                                                },
                                                onOpenPodcast = { currentTab = AppTab.PODCAST },
                                                onOpenFlashcards = { currentTab = AppTab.CARDS }
                                            )
                                            AppTab.PODCAST -> PodcastStudioScreen(
                                                episodes = episodes,
                                                attachedFile = attachedFile,
                                                aiGenState = aiGenState,
                                                teacherQaState = teacherQaState,
                                                voiceState = voiceState,
                                                onAttachUri = { uri -> viewModel.attachUri(context, uri) },
                                                onClearAttachment = { viewModel.clearAttachment() },
                                                onGenerateLesson = { notes, subj ->
                                                    viewModel.generateLessonPodcast(notes, subj)
                                                },
                                                onDismissError = { viewModel.dismissAiGenError() },
                                                onPlayEpisode = { ep, idx -> viewModel.playEpisode(ep, idx) },
                                                onTogglePlayPause = { viewModel.toggleVoicePlayPause() },
                                                onNextSegment = { viewModel.nextVoiceSegment() },
                                                onPrevSegment = { viewModel.previousVoiceSegment() },
                                                onStopVoice = { viewModel.stopVoice() },
                                                onSetPace = { r, lbl -> viewModel.setVoicePace(r, lbl) },
                                                onAskTeacher = { ep, q -> viewModel.askTeacherQuestion(ep, q) },
                                                onClearQa = { viewModel.clearTeacherQa() },
                                                onDeleteEpisode = { id -> viewModel.deleteEpisode(id) },
                                                onOpenFlashcards = { currentTab = AppTab.CARDS }
                                            )
                                            AppTab.CARDS -> FlashcardsScreen(
                                                flashcards = flashcards,
                                                onSpeakCard = { card, text -> viewModel.speakFlashcard(card, text) },
                                                onToggleMastered = { card -> viewModel.toggleFlashcardMastered(card) },
                                                onOpenPodcastStudio = { currentTab = AppTab.PODCAST }
                                            )
                                            AppTab.AVATAR -> Column(modifier = Modifier.fillMaxSize()) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    FilterChip(
                                                        selected = !showBoutiqueInAvatar,
                                                        onClick = { showBoutiqueInAvatar = false },
                                                        leadingIcon = {
                                                            Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        },
                                                        label = { Text("3D Studio") },
                                                        modifier = Modifier.testTag("subtab_studio")
                                                    )
                                                    FilterChip(
                                                        selected = showBoutiqueInAvatar,
                                                        onClick = { showBoutiqueInAvatar = true },
                                                        leadingIcon = {
                                                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        },
                                                        label = { Text("EP Boutique") },
                                                        modifier = Modifier.testTag("subtab_boutique")
                                                    )
                                                }
                                                if (showBoutiqueInAvatar) {
                                                    BoutiqueShopScreen(
                                                        profile = profile,
                                                        isSaving = isSaving,
                                                        onBuyItem = { item -> viewModel.buyShopItem(item, profile) }
                                                    )
                                                } else {
                                                    AvatarStudioScreen(
                                                        profile = profile,
                                                        isSaving = isSaving,
                                                        onSaveAvatar = { skin, hair, outfit, accessory, accent, expr ->
                                                            viewModel.saveAvatar(skin, hair, outfit, accessory, accent, expr)
                                                        },
                                                        onOpenShop = { showBoutiqueInAvatar = true }
                                                    )
                                                }
                                            }
                                            AppTab.ID -> StudentIdScreen(
                                                profile = profile,
                                                isSaving = isSaving,
                                                onUpdateIdentity = { name, track ->
                                                    viewModel.updateStudentIdentity(name, track)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
