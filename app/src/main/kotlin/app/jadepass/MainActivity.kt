package app.jadepass

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.jadepass.data.ContentRegistry
import app.jadepass.data.SeedContent
import app.jadepass.data.StoryContent
import app.jadepass.data.ThemeMode
import app.jadepass.data.readThemeHint
import app.jadepass.ui.components.AaReadingSettingsSheet
import app.jadepass.ui.components.JadePassLogoBadge
import app.jadepass.ui.components.PassSettingsSheet
import app.jadepass.ui.components.WordGlossSheet
import app.jadepass.ui.screens.CompanionPassScreen
import app.jadepass.ui.screens.DictionarySearchScreen
import app.jadepass.ui.screens.LessonChatScreen
import app.jadepass.ui.screens.OnboardingOrderScreen
import app.jadepass.ui.screens.OnboardingTrackScreen
import app.jadepass.ui.screens.PocketCinemaShelfScreen
import app.jadepass.ui.screens.RailHomeScreen
import app.jadepass.ui.screens.ReviewScreen
import app.jadepass.ui.screens.ShareCardScreen
import app.jadepass.ui.screens.SoundLabScreen
import app.jadepass.ui.screens.StoryReaderScreen
import app.jadepass.ui.screens.ToneDuelScreen
import app.jadepass.ui.screens.XRayLabScreen
import app.jadepass.ui.theme.JadePassTheme
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassViewModel

private enum class Route {
    ONBOARD_PICK,
    ONBOARD_ORDER,
    HOME,
    CINEMA,
    READER,
    XRAY_LAB,
    SEARCH,
    LESSON,
    SOUND_LAB,
    TONE_DUEL,
    COMPANION,
    REVIEW,
    SHARE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val initialTheme = readThemeHint(this)
        setTheme(
            if (initialTheme == ThemeMode.PAPER_TEA) R.style.Theme_JadePass_PaperTea
            else R.style.Theme_JadePass
        )
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(
            ColorDrawable(
                getColor(
                    if (initialTheme == ThemeMode.PAPER_TEA) R.color.jadepass_window_bg_light
                    else R.color.jadepass_window_bg_dark
                )
            )
        )
        enableEdgeToEdge()
        setContent {
            val vm: JadePassViewModel = viewModel()
            JadePassApp(vm)
        }
    }
}

@Composable
private fun JadePassApp(vm: JadePassViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var route by rememberSaveable { mutableStateOf(Route.ONBOARD_PICK) }
    var activeStoryId by rememberSaveable { mutableStateOf(ContentRegistry.activeStories.first().storyId) }
    var initialRouteResolved by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Skip onboarding automatically for returning users once DataStore loads
    LaunchedEffect(state.prefsLoaded) {
        if (state.prefsLoaded && !initialRouteResolved) {
            route = if (state.hasOnboarded) Route.HOME else Route.ONBOARD_PICK
            initialRouteResolved = true
        }
    }

    // Proper Android hardware/gesture Back navigation across all routes
    BackHandler(enabled = initialRouteResolved && route != Route.HOME && (route != Route.ONBOARD_PICK || state.hasOnboarded)) {
        vm.stopAudio()
        route = when (route) {
            Route.READER, Route.XRAY_LAB -> Route.CINEMA
            Route.ONBOARD_ORDER -> if (state.hasOnboarded) Route.HOME else Route.ONBOARD_PICK
            else -> Route.HOME
        }
    }

    // Zero-permission SAF JSON backup launchers
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.importBackup(uri)
    }

    // Cancel active speech when leaving foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) vm.stopAudio()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        val actionLabel = if (state.lastUndo != null && msg.startsWith("Graded")) "Undo" else null
        val res = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Short
        )
        if (res == SnackbarResult.ActionPerformed) vm.undoLastGrade()
        else vm.dismissToast()
    }

    JadePassTheme(themeMode = state.display.themeMode, toneMode = state.display.toneMode) {
        val colors = LocalJadePassColors.current
        val view = LocalView.current
        LaunchedEffect(colors.bg) {
            view.context.findActivity()?.window?.setBackgroundDrawable(
                ColorDrawable(colors.bg.toArgb())
            )
        }
        SideEffect {
            val activity = view.context.findActivity()
            if (activity != null) {
                val controller = WindowCompat.getInsetsController(activity.window, view)
                controller.isAppearanceLightStatusBars = !colors.isDark
                controller.isAppearanceLightNavigationBars = !colors.isDark
            }
        }
        if (!initialRouteResolved) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.bg),
                contentAlignment = Alignment.Center
            ) {
                JadePassLogoBadge(backgroundColor = colors.jade)
            }
            return@JadePassTheme
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
        ) {
            when (route) {
                Route.ONBOARD_PICK -> OnboardingTrackScreen(
                    state = state,
                    onBack = if (state.hasOnboarded) { { route = Route.HOME } } else null,
                    onOpenAa = { vm.setAaSheetOpen(true) },
                    onPickTrack = { track ->
                        vm.selectPrimaryTrack(track)
                        route = if (state.hasOnboarded) Route.HOME else Route.ONBOARD_ORDER
                    }
                )
                Route.ONBOARD_ORDER -> OnboardingOrderScreen(
                    state = state,
                    onBack = { route = if (state.hasOnboarded) Route.HOME else Route.ONBOARD_PICK },
                    onToggleSlow = { vm.updateDisplay { it.copy(slowAudio = !it.slowAudio) } },
                    onOrder = { vm.markOnboardOrdered() },
                    onPlayWaiter = { text, lang -> vm.playSpeech("waiter", text, lang) },
                    onToggleBridge = { vm.toggleOnboardBridge() },
                    onOpenAa = { vm.setAaSheetOpen(true) },
                    onContinueToHome = {
                        vm.stopAudio()
                        vm.completeOnboarding()
                        route = Route.HOME
                    }
                )
                Route.LESSON -> LessonChatScreen(
                    state = state,
                    onBack = {
                        vm.stopAudio()
                        route = Route.HOME
                    },
                    onToggleSlow = { vm.updateDisplay { it.copy(slowAudio = !it.slowAudio) } },
                    onOpenAa = { vm.setAaSheetOpen(true) },
                    onWordTap = { uid -> vm.openWordSheet(uid) },
                    onPlayAudio = { id, text, lang, clipId, speakerId ->
                        vm.playSpeech(id, text, lang, clipId = clipId, speakerId = speakerId)
                    },
                    onPlaySlow = { id, text, lang, clipId, speakerId ->
                        vm.playSpeech(id, text, lang, speedOverride = 0.75f, clipId = clipId, speakerId = speakerId)
                    },
                    onMaybeAutoPlayIncomingTurn = { turnKey, id, text, lang, clipId, speakerId ->
                        vm.maybeAutoPlayIncomingTurn(turnKey, id, text, lang, clipId, speakerId)
                    },
                    onDictLongPress = { vm.markDictLongPressUsed() },
                    onSlowLongPress = { vm.markSlowLongPressUsed() },
                    onChooseReply = { id -> vm.chooseChatReply(id) },
                    onResetChat = { vm.resetChat() },
                    onSetPeekLens = { lens -> vm.setPeekLens(lens) },
                    onNextEpisode = { nextId ->
                        vm.stopAudio()
                        vm.openEpisode(nextId)
                    },
                    onGoReview = {
                        vm.stopAudio()
                        vm.prepareReviewTab()
                        route = Route.REVIEW
                    }
                )
                Route.READER -> {
                    val story = ContentRegistry.activeStories.firstOrNull { it.storyId == activeStoryId }
                        ?: ContentRegistry.activeStories.first()
                    StoryReaderScreen(
                        story = story,
                        state = state,
                        playbackEndedEvents = vm.playbackEndedEvents,
                        onBack = {
                            vm.stopAudio()
                            route = Route.CINEMA
                        },
                        onOpenAa = { vm.setAaSheetOpen(true) },
                        onWordTap = { uid -> vm.openWordSheet(uid) },
                        onPlayAudio = { id, text, lang, spd, clipId ->
                            vm.playSpeech(id, text, lang, speedOverride = spd, clipId = clipId)
                        },
                        onStopAudio = { vm.stopAudio() },
                        onSetPeekLens = { lens -> vm.setPeekLens(lens) },
                        onMarkComplete = { sid -> vm.markStoryDone(sid) }
                    )
                }
                Route.XRAY_LAB -> XRayLabScreen(
                    state = state,
                    onBack = {
                        vm.stopAudio()
                        route = Route.CINEMA
                    },
                    onPlayAudio = { id, text, lang -> vm.playSpeech(id, text, lang) }
                )
                Route.SOUND_LAB -> SoundLabScreen(
                    state = state,
                    onBack = {
                        vm.stopAudio()
                        route = Route.HOME
                    },
                    onToggleSlow = { vm.updateDisplay { it.copy(slowAudio = !it.slowAudio) } },
                    onPlayAudio = { id, text, lang, clipId, speakerId ->
                        vm.playSpeech(id, text, lang, clipId = clipId, speakerId = speakerId)
                    },
                    onPlaySlow = { id, text, lang, clipId, speakerId ->
                        vm.playSpeech(id, text, lang, speedOverride = 0.75f, clipId = clipId, speakerId = speakerId)
                    },
                    onCompleteLab = { vm.markSoundLabDone() }
                )
                Route.TONE_DUEL -> ToneDuelScreen(
                    state = state,
                    onBack = {
                        vm.stopAudio()
                        route = Route.HOME
                    },
                    onPlayAudio = { id, text, lang -> vm.playSpeech(id, text, lang) },
                    onToneDuelPassed = { targetId ->
                        vm.recordToneDuelPass(targetId)
                        vm.showToast("Tone target passed! +15 Mastery pts")
                    },
                    onQuietBypass = {
                        val next = !state.display.quietMode
                        vm.updateDisplay { it.copy(quietMode = next) }
                        vm.showToast(
                            if (next) "Quiet Mode on — auto-play muted"
                            else "Quiet Mode off"
                        )
                    },
                    onShowNotice = { msg -> vm.showToast(msg) }
                )
                Route.COMPANION -> CompanionPassScreen(
                    state = state,
                    onBack = { route = Route.HOME },
                    onSelectCompanion = { c -> vm.selectCompanion(c) },
                    onToggleCosmetic = { id -> vm.toggleCosmetic(id) },
                    onToggleHideRankings = { vm.toggleHideRankings() }
                )
                Route.HOME, Route.CINEMA, Route.SEARCH, Route.REVIEW, Route.SHARE -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        when (route) {
                            Route.HOME -> RailHomeScreen(
                                state = state,
                                onOpenTracks = { route = Route.ONBOARD_PICK },
                                onOpenAa = { vm.setAaSheetOpen(true) },
                                onOpenPass = { vm.setPassSheetOpen(true) },
                                onOpenSoundLab = {
                                    vm.stopAudio()
                                    route = Route.SOUND_LAB
                                },
                                onOpenToneDuel = {
                                    vm.stopAudio()
                                    route = Route.TONE_DUEL
                                },
                                onOpenCompanion = {
                                    vm.stopAudio()
                                    route = Route.COMPANION
                                },
                                onReplayEp1 = { route = Route.ONBOARD_ORDER },
                                onOpenEpisode = { episodeId ->
                                    vm.openEpisode(episodeId)
                                    route = Route.LESSON
                                },
                                onSelectLine = { lineId -> vm.selectCityLine(lineId) },
                                onLockedTap = { msg -> vm.showToast(msg) }
                            )
                            Route.CINEMA -> PocketCinemaShelfScreen(
                                state = state,
                                onOpenAa = { vm.setAaSheetOpen(true) },
                                onOpenStory = { sid ->
                                    activeStoryId = sid
                                    vm.setPeekLens(state.primaryTrack)
                                    route = Route.READER
                                },
                                onOpenXRayLab = {
                                    vm.stopAudio()
                                    route = Route.XRAY_LAB
                                }
                            )
                            Route.SEARCH -> DictionarySearchScreen(
                                state = state,
                                onQueryChange = { q -> vm.updateSearchQuery(q) },
                                onFilterChange = { f -> vm.updateSearchFilter(f) },
                                onOpenEntry = { entry -> vm.openDictEntry(entry) },
                                onToggleSave = { uid -> vm.toggleSaveWord(uid) },
                                onOpenAa = { vm.setAaSheetOpen(true) }
                            )
                            Route.REVIEW -> ReviewScreen(
                                state = state,
                                onToggleSlow = { vm.updateDisplay { it.copy(slowAudio = !it.slowAudio) } },
                                onOpenAa = { vm.setAaSheetOpen(true) },
                                onPlayAudio = { id, text, lang, clipId -> vm.playSpeech(id, text, lang, clipId = clipId) },
                                onPlaySlow = { id, text, lang, clipId -> vm.playSpeech(id, text, lang, speedOverride = 0.75f, clipId = clipId) },
                                onFlip = { vm.flipReviewCard() },
                                onToggleBridge = { vm.toggleReviewBridgePeek() },
                                onGrade = { rating -> vm.gradeReviewCard(rating) },
                                onSetLineFilter = { lineId -> vm.setReviewLineFilter(lineId) },
                                onGrantExtraNewCards = { n -> vm.grantExtraNewCards(n) },
                                onStartPracticeAhead = { vm.startPracticeAhead() },
                                onReset = { vm.resetReviewSession() },
                                onBackHome = { route = Route.HOME }
                            )
                            Route.SHARE -> ShareCardScreen(
                                state = state,
                                onPageChanged = { idx -> vm.setShareIndex(idx) },
                                onSetCardDark = { dark -> vm.setShareDark(dark) },
                                onPlayAudio = { id, text, lang, clipId -> vm.playSpeech(id, text, lang, clipId = clipId) },
                                onPlaySlow = { id, text, lang, clipId -> vm.playSpeech(id, text, lang, speedOverride = 0.75f, clipId = clipId) },
                                onExportBitmap = { bmp -> vm.exportShareCard(bmp) }
                            )
                            else -> Unit
                        }
                    }

                    MainBottomNav(
                        active = route,
                        pendingReviewCount = state.dueCardKeys.size,
                        onNavigate = { target ->
                            vm.stopAudio()
                            if (target == Route.REVIEW) vm.prepareReviewTab()
                            route = target
                        }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = when (route) {
                        Route.LESSON, Route.SOUND_LAB, Route.READER -> 118.dp
                        Route.REVIEW -> 148.dp
                        else -> 76.dp
                    })
            ) { data ->
                androidx.compose.material3.Snackbar(
                    snackbarData = data,
                    containerColor = colors.surface2,
                    contentColor = colors.text,
                    actionColor = colors.jade
                )
            }

            // Live Aa Settings Sheet (uses peekLens inside lessons/stories, primaryTrack elsewhere!)
            if (state.showAaSheet) {
                val previewTrack = if (route == Route.LESSON || route == Route.READER) state.peekLens else state.primaryTrack
                AaReadingSettingsSheet(
                    display = state.display,
                    peekLens = previewTrack,
                    onUpdate = { transform -> vm.updateDisplay(transform) },
                    onDismiss = { vm.setAaSheetOpen(false) }
                )
            }

            // Passport Stamps / Jade Companion / SAF JSON Backup / Credits Sheet
            if (state.showPassSheet) {
                PassSettingsSheet(
                    stamps = state.stamps(),
                    savedCount = state.savedWordUids.size,
                    dictMeta = state.dictMeta,
                    fileCount = state.totalFileCount,
                    clipIdCount = state.totalClipIdCount,
                    completedEpisodeIds = state.completedEpisodeIds,
                    onOpenCompanion = {
                        vm.stopAudio()
                        vm.setPassSheetOpen(false)
                        route = Route.COMPANION
                    },
                    onExportBackup = {
                        vm.setPassSheetOpen(false)
                        exportBackupLauncher.launch("jadepass-backup.json")
                    },
                    onImportBackup = {
                        vm.setPassSheetOpen(false)
                        importBackupLauncher.launch(arrayOf("application/json", "text/*"))
                    },
                    onOpenTracks = {
                        vm.setPassSheetOpen(false)
                        route = Route.ONBOARD_PICK
                    },
                    onDismiss = { vm.setPassSheetOpen(false) }
                )
            }

            // Word Gloss / X-Ray Sheet (backed by SeedContent + isolated dictionary.db!)
            val selectedWord = state.selectedWordEntry ?: state.selectedWordUid?.let { SeedContent.words[it] }
            if (selectedWord != null) {
                WordGlossSheet(
                    word = selectedWord,
                    display = state.display,
                    isSaved = selectedWord.entryUid in state.savedWordUids,
                    playingId = state.playingId,
                    onToggleSave = { vm.toggleSaveWord(selectedWord.entryUid) },
                    onPlayHk = {
                        if (selectedWord.jyutping.isNotBlank()) {
                            vm.playSpeech("w_hk", selectedWord.hk, "zh-HK")
                        }
                    },
                    onPlayMando = {
                        val mandarinText = selectedWord.mandarinEquivSc?.takeIf { it.isNotBlank() }
                            ?: selectedWord.mandarinEquivHk?.takeIf { it.isNotBlank() }
                        if (mandarinText != null) {
                            vm.playSpeech("w_cn", mandarinText, "zh-CN")
                        }
                    },
                    onDismiss = { vm.closeWordSheet() }
                )
            }
        }
    }
}

@Composable
private fun MainBottomNav(
    active: Route,
    pendingReviewCount: Int,
    onNavigate: (Route) -> Unit
) {
    val colors = LocalJadePassColors.current
    Column(modifier = Modifier.fillMaxWidth().background(colors.bg)) {
        HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            NavTabItem("Home", active == Route.HOME, null, Modifier.weight(1f), {
                Icon(Icons.Rounded.Home, contentDescription = null)
            }) { onNavigate(Route.HOME) }
            NavTabItem("Read", active == Route.CINEMA, null, Modifier.weight(1f), {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
            }) { onNavigate(Route.CINEMA) }
            NavTabItem("Search", active == Route.SEARCH, null, Modifier.weight(1f), {
                Icon(Icons.Rounded.Search, contentDescription = null)
            }) { onNavigate(Route.SEARCH) }
            NavTabItem("Review", active == Route.REVIEW, pendingReviewCount.takeIf { it > 0 }, Modifier.weight(1f), {
                Icon(Icons.Rounded.Layers, contentDescription = null)
            }) { onNavigate(Route.REVIEW) }
            NavTabItem("Share", active == Route.SHARE, null, Modifier.weight(1f), {
                Icon(Icons.Rounded.Style, contentDescription = null)
            }) { onNavigate(Route.SHARE) }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    active: Boolean,
    badge: Int?,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val tint = if (active) colors.jade else colors.muted
    val a11yDesc = if (badge != null) "$label, $badge due" else label
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .heightIn(min = 50.dp)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .clearAndSetSemantics {
                role = Role.Tab
                selected = active
                contentDescription = a11yDesc
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides tint
            ) {
                icon()
            }
            if (badge != null) {
                Text(
                    "$badge",
                    color = colors.inkOnAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-4).dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.amber)
                        .padding(horizontal = 4.dp)
                )
            }
        }
        Text(
            label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
