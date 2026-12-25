package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.signOut
import com.example.ui.components.LabGridBackground
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LearnTab
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.ToolsTab
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabSurface
import com.example.ui.theme.TextMuted

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    DASHBOARD("Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    SCANNER("Scanner", Icons.Filled.CenterFocusStrong, Icons.Outlined.CenterFocusStrong),
    LIBRARY("Library", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    TOOLS("Tools", Icons.Filled.Build, Icons.Outlined.Build),
    LEARN("Learn", Icons.Filled.School, Icons.Outlined.School),
}

@Composable
fun ElectroVisionShell(
    userEmail: String?,
    viewModel: MainViewModel,
    screenProtectionEnabled: Boolean,
    appLockEnabled: Boolean,
    deviceLockConfigured: Boolean,
    onToggleScreenProtection: (Boolean) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var toolsTab by remember { mutableStateOf(ToolsTab.RESISTOR) }
    var learnTab by remember { mutableStateOf(LearnTab.LESSONS) }

    val scansState by viewModel.scansState.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
    val lessonProgressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val resistorState by viewModel.resistorState.collectAsStateWithLifecycle()
    val libraryCategory by viewModel.libraryCategory.collectAsStateWithLifecycle()
    val libraryQuery by viewModel.libraryQuery.collectAsStateWithLifecycle()
    val icQuery by viewModel.icQuery.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val assistantContext by viewModel.assistantContext.collectAsStateWithLifecycle()
    val isAssistantTyping by viewModel.isAssistantTyping.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMsg) {
        if (snackbarMsg != null) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.clearSnackbar()
        }
    }

    LabGridBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = LabSurface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = CyanContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = LabSurface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = CyanContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                    ),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            AppTab.DASHBOARD -> DashboardScreen(
                                userEmail = userEmail,
                                scansState = scansState,
                                quizState = quizResultsState,
                                lessonState = lessonProgressState,
                                screenProtectionEnabled = screenProtectionEnabled,
                                appLockEnabled = appLockEnabled,
                                deviceLockConfigured = deviceLockConfigured,
                                onToggleScreenProtection = onToggleScreenProtection,
                                onToggleAppLock = onToggleAppLock,
                                onLockNow = onLockNow,
                                onOpenScanner = { currentTab = AppTab.SCANNER },
                                onOpenCategory = { cat ->
                                    viewModel.setLibraryCategory(cat)
                                    viewModel.setLibraryQuery("")
                                    currentTab = AppTab.LIBRARY
                                },
                                onSearchLibrary = { q ->
                                    viewModel.setLibraryCategory(null)
                                    viewModel.setLibraryQuery(q)
                                    currentTab = AppTab.LIBRARY
                                },
                                onOpenResistorCalc = {
                                    toolsTab = ToolsTab.RESISTOR
                                    currentTab = AppTab.TOOLS
                                },
                                onOpenIcExplorer = {
                                    toolsTab = ToolsTab.IC_EXPLORER
                                    currentTab = AppTab.TOOLS
                                },
                                onOpenHistory = {
                                    toolsTab = ToolsTab.HISTORY
                                    currentTab = AppTab.TOOLS
                                },
                                onOpenLearn = {
                                    learnTab = LearnTab.LESSONS
                                    currentTab = AppTab.LEARN
                                },
                                onOpenTutor = {
                                    learnTab = LearnTab.AI_TUTOR
                                    currentTab = AppTab.LEARN
                                },
                                onSignOut = {
                                    signOut(credentialManager, scope, onSignOutComplete = onSignedOut)
                                },
                            )

                            AppTab.SCANNER -> ScannerScreen(
                                scannerState = scannerState,
                                onImageCaptured = viewModel::setCapturedImage,
                                onIdentify = viewModel::identifyCurrentImage,
                                onRetake = viewModel::resetScanner,
                                onSaveToHistory = viewModel::saveCurrentScanToHistory,
                                onAskAiTutor = { ctx ->
                                    viewModel.attachComponentContext(ctx)
                                    learnTab = LearnTab.AI_TUTOR
                                    currentTab = AppTab.LEARN
                                },
                                onOpenIcExplorer = { part ->
                                    viewModel.setIcQuery(part)
                                    toolsTab = ToolsTab.IC_EXPLORER
                                    currentTab = AppTab.TOOLS
                                },
                                onMessage = viewModel::showMessage,
                            )

                            AppTab.LIBRARY -> LibraryScreen(
                                selectedCategory = libraryCategory,
                                query = libraryQuery,
                                onCategorySelected = viewModel::setLibraryCategory,
                                onQueryChange = viewModel::setLibraryQuery,
                            )

                            AppTab.TOOLS -> ToolsScreen(
                                activeTab = toolsTab,
                                onSelectTab = { toolsTab = it },
                                resistorState = resistorState,
                                onBandCountChange = viewModel::setBandCount,
                                onBand1 = viewModel::setBand1,
                                onBand2 = viewModel::setBand2,
                                onBand3 = viewModel::setBand3,
                                onMultiplier = viewModel::setMultiplier,
                                onTolerance = viewModel::setTolerance,
                                onTempCoeff = viewModel::setTempCoeff,
                                icQuery = icQuery,
                                onIcQueryChange = viewModel::setIcQuery,
                                scansState = scansState,
                                onUpdateNotes = viewModel::updateScanNotes,
                                onDeleteScan = viewModel::deleteScan,
                                onOpenScanner = { currentTab = AppTab.SCANNER },
                            )

                            AppTab.LEARN -> LearnScreen(
                                activeTab = learnTab,
                                onSelectTab = { learnTab = it },
                                lessonProgressState = lessonProgressState,
                                onToggleLesson = viewModel::toggleLessonCompleted,
                                quizState = quizState,
                                quizResultsState = quizResultsState,
                                onStartQuiz = viewModel::startQuiz,
                                onSelectQuizAnswer = viewModel::selectQuizAnswer,
                                onNextQuestion = viewModel::nextQuizQuestion,
                                onExitQuiz = viewModel::exitQuiz,
                                chatMessages = chatMessages,
                                assistantContext = assistantContext,
                                isAssistantTyping = isAssistantTyping,
                                onClearContext = { viewModel.attachComponentContext(null) },
                                onAskAssistant = viewModel::askAssistant,
                                onClearChat = viewModel::clearChat,
                                onOpenLibrary = { currentTab = AppTab.LIBRARY },
                            )
                        }
                    }
                }
            }
        }
    }
}
