package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CoachingRepository
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.localization.LanguagePreferences
import com.example.localization.bi
import com.example.model.TestSeries
import com.example.model.UiState
import com.example.ui.CoachingViewModel
import com.example.ui.components.RJTopBar
import com.example.ui.screens.AboutAndContactScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppRoutes
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateTestScreen
import com.example.ui.screens.DailyPracticeScreen
import com.example.ui.screens.DownloadAppScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.JobAlertsScreen
import com.example.ui.screens.JoinUsScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LiveTestPlayerScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ScoreAndRankCalculatorScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.StudyTimetableScreen
import com.example.ui.screens.TestSeriesScreen
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RJCoachingTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RJCoachingTheme {
                RJCoachingRootApp()
            }
        }
    }
}

private data class NavTabItem(
    val route: String,
    val labelHi: String,
    val labelEn: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun RJCoachingRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val langPrefs = remember(context) { LanguagePreferences(context.applicationContext) }
    val preAuthLang by langPrefs.languageFlow.collectAsState(initial = AppLang.HI)

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var firebaseUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (showSplash) {
        SplashScreen(
            lang = preAuthLang,
            onFinished = { showSplash = false }
        )
        return
    }

    val currentUser = firebaseUser
    if (currentUser == null) {
        AuthScreen(
            lang = preAuthLang,
            onSelectLanguage = { selected ->
                scope.launch { langPrefs.setLanguage(selected) }
            },
            onAuthSuccess = {
                firebaseUser = Firebase.auth.currentUser
            }
        )
        return
    }

    key(currentUser.uid) {
        val appContext = context.applicationContext
        val viewModel: CoachingViewModel = viewModel(
            key = currentUser.uid,
            factory = viewModelFactory {
                initializer {
                    val db = FirebaseFirestore.getInstance(
                        appContext.getString(R.string.firestore_database_id)
                    )
                    CoachingViewModel(
                        repository = CoachingRepository(db),
                        langPrefs = LanguagePreferences(appContext),
                        currentUserId = currentUser.uid,
                        firebaseUser = Firebase.auth.currentUser
                    )
                }
            }
        )
        MainAuthenticatedShell(
            currentUserId = currentUser.uid,
            viewModel = viewModel
        )
    }
}

@Composable
private fun MainAuthenticatedShell(
    currentUserId: String,
    viewModel: CoachingViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    val lang by viewModel.language.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val seriesState by viewModel.testSeries.collectAsStateWithLifecycle()
    val questionsState by viewModel.questions.collectAsStateWithLifecycle()
    val customTestsState by viewModel.customTests.collectAsStateWithLifecycle()
    val attemptsState by viewModel.myAttempts.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboard.collectAsStateWithLifecycle()
    val materialsState by viewModel.studyMaterials.collectAsStateWithLifecycle()
    val affairsState by viewModel.currentAffairs.collectAsStateWithLifecycle()
    val jobsState by viewModel.jobAlerts.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val enquiriesState by viewModel.myEnquiries.collectAsStateWithLifecycle()
    val paymentsState by viewModel.myPayments.collectAsStateWithLifecycle()
    val releasesState by viewModel.appReleases.collectAsStateWithLifecycle()
    val timetableState by viewModel.timetable.collectAsStateWithLifecycle()

    val allAttempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val allEnquiries by viewModel.allEnquiries.collectAsStateWithLifecycle()
    val allPayments by viewModel.allPayments.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()

    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val seriesList = (seriesState as? UiState.Success)?.data.orEmpty()
    val questions = (questionsState as? UiState.Success)?.data.orEmpty()
    val customTests = (customTestsState as? UiState.Success)?.data.orEmpty()
    val myAttempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val materials = (materialsState as? UiState.Success)?.data.orEmpty()
    val currentAffairs = (affairsState as? UiState.Success)?.data.orEmpty()
    val jobAlerts = (jobsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val myEnquiries = (enquiriesState as? UiState.Success)?.data.orEmpty()
    val myPayments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val releases = (releasesState as? UiState.Success)?.data.orEmpty()
    val timetable = (timetableState as? UiState.Success)?.data.orEmpty()

    val latestRelease = releases.firstOrNull { it.latest } ?: releases.firstOrNull()

    val navTabs = listOf(
        NavTabItem(AppRoutes.HOME, "होम", "Home", Icons.Default.Home, "nav_home"),
        NavTabItem(AppRoutes.TESTS, "टेस्ट", "Tests", Icons.Default.Quiz, "nav_tests"),
        NavTabItem(AppRoutes.STUDY, "अध्ययन", "Study", Icons.AutoMirrored.Filled.MenuBook, "nav_study"),
        NavTabItem(AppRoutes.JOBS, "जॉब्स", "Jobs", Icons.Default.WorkOutline, "nav_jobs"),
        NavTabItem(AppRoutes.PROFILE, "प्रोफ़ाइल", "Profile", Icons.Default.Person, "nav_profile")
    )

    val topLevelRoutes = setOf(
        AppRoutes.HOME,
        AppRoutes.TESTS,
        AppRoutes.STUDY,
        AppRoutes.JOBS,
        AppRoutes.PROFILE
    )
    val isLiveTest = currentRoute.startsWith(AppRoutes.LIVE_TEST) ||
        currentRoute.startsWith("live_custom_test")
    val showTopBar = !isLiveTest
    val showNavigationChrome = currentRoute in topLevelRoutes

    val topBarTitle = when {
        currentRoute == AppRoutes.HOME -> AppCopy.BRAND_NAME
        currentRoute.startsWith(AppRoutes.TESTS) -> AppCopy.testsTitle(lang)
        currentRoute.startsWith(AppRoutes.STUDY) -> AppCopy.studyTitle(lang)
        currentRoute.startsWith(AppRoutes.JOBS) -> AppCopy.jobsTitle(lang)
        currentRoute == AppRoutes.PROFILE -> AppCopy.profileTitle(lang)
        currentRoute == AppRoutes.ADMIN -> AppCopy.adminTitle(lang)
        currentRoute == AppRoutes.DOWNLOAD_APP -> bi("ऐप डाउनलोड (APK)", "Download App (APK)", lang)
        currentRoute == AppRoutes.CREATE_TEST -> bi("टेस्ट बनाएँ", "Create Test", lang)
        currentRoute == AppRoutes.DAILY_PRACTICE -> bi("दैनिक अभ्यास", "Daily Practice", lang)
        currentRoute == AppRoutes.TIMETABLE -> bi("स्टडी टाइम टेबल", "Study Time Table", lang)
        currentRoute == AppRoutes.SCORE_CALC -> bi("स्कोर कैलकुलेटर", "Score Calculator", lang)
        currentRoute == AppRoutes.RANK_CALC -> bi("रैंक कैलकुलेटर", "Rank Calculator", lang)
        currentRoute == AppRoutes.LEADERBOARD -> bi("लीडरबोर्ड", "Leaderboard", lang)
        currentRoute == AppRoutes.JOIN_US -> bi("हमसे जुड़ें (प्रवेश)", "Join Us", lang)
        currentRoute == AppRoutes.ABOUT_US -> bi("हमारे बारे में", "About Us", lang)
        currentRoute == AppRoutes.CONTACT_US -> bi("संपर्क करें", "Contact Us", lang)
        currentRoute == AppRoutes.NOTIFICATIONS -> bi("सूचनाएँ", "Notifications", lang)
        else -> AppCopy.BRAND_NAME
    }

    val navigateToTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val startSeriesHandler: (TestSeries) -> Unit = { series ->
        val enrolled = profile?.enrolledSeriesIds.orEmpty().contains(series.id)
        if (!series.paidSeries || enrolled || isAdmin) {
            navController.navigate("${AppRoutes.LIVE_TEST}/${series.id}")
        } else {
            viewModel.showToast(
                bi(
                    "यह पेड टेस्ट सीरीज है — अनलॉक करने के लिए भुगतान करें।",
                    "Unlock this paid test series to start.",
                    lang
                )
            )
            navController.navigate("${AppRoutes.TESTS_FILTERED}/PAID")
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (showTopBar) {
                    RJTopBar(
                        title = topBarTitle,
                        lang = lang,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onBack = if (!showNavigationChrome) {
                            { navController.popBackStack() }
                        } else null,
                        actions = {
                            if (currentRoute != AppRoutes.NOTIFICATIONS) {
                                IconButton(
                                    onClick = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_notifications")
                                ) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = bi("सूचनाएँ", "Notifications", lang)
                                    )
                                }
                            }
                            if (currentRoute != AppRoutes.DOWNLOAD_APP) {
                                IconButton(
                                    onClick = { navController.navigate(AppRoutes.DOWNLOAD_APP) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_download_apk")
                                ) {
                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = bi("ऐप डाउनलोड", "Download APK", lang)
                                    )
                                }
                            }
                            if (isAdmin && currentRoute != AppRoutes.ADMIN) {
                                IconButton(
                                    onClick = { navController.navigate(AppRoutes.ADMIN) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_admin")
                                ) {
                                    Icon(
                                        Icons.Default.AdminPanelSettings,
                                        contentDescription = bi("एडमिन पैनल", "Admin Panel", lang)
                                    )
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (showNavigationChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = bi(tab.labelHi, tab.labelEn, lang)
                                    )
                                },
                                label = {
                                    Text(
                                        text = bi(tab.labelHi, tab.labelEn, lang),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandRoyalBlue,
                                    selectedTextColor = BrandRoyalBlue,
                                    indicatorColor = BrandOrange.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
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
                if (showNavigationChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = bi(tab.labelHi, tab.labelEn, lang)
                                    )
                                },
                                label = {
                                    Text(
                                        text = bi(tab.labelHi, tab.labelEn, lang),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrandRoyalBlue,
                                    selectedTextColor = BrandRoyalBlue,
                                    indicatorColor = BrandOrange.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                        if (isAdmin) {
                            Spacer(Modifier.weight(1f))
                            NavigationRailItem(
                                selected = currentRoute == AppRoutes.ADMIN,
                                onClick = { navController.navigate(AppRoutes.ADMIN) },
                                icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
                                label = { Text("Admin") }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (useRail && currentRoute != AppRoutes.ADMIN) {
                                    Modifier.widthIn(max = 960.dp)
                                } else Modifier
                            )
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.HOME
                        ) {
                            composable(AppRoutes.HOME) {
                                HomeDashboardScreen(
                                    lang = lang,
                                    profile = profile,
                                    isAdmin = isAdmin,
                                    seriesList = seriesList,
                                    attempts = myAttempts,
                                    leaderboard = leaderboard,
                                    notifications = notifications,
                                    latestRelease = latestRelease,
                                    onNavigate = { route ->
                                        if (route in topLevelRoutes) navigateToTopTab(route)
                                        else navController.navigate(route)
                                    },
                                    onStartSeries = startSeriesHandler
                                )
                            }

                            composable(AppRoutes.TESTS) {
                                TestSeriesScreen(
                                    lang = lang,
                                    initialCategory = "ALL",
                                    profile = profile,
                                    seriesList = seriesList,
                                    questions = questions,
                                    customTests = customTests,
                                    attempts = myAttempts,
                                    onStartSeries = startSeriesHandler,
                                    onStartCustomTest = { custom ->
                                        navController.navigate("live_custom_test/${custom.id}")
                                    },
                                    onPurchaseSeries = { series, method, onDone ->
                                        viewModel.purchaseSeries(series, method) { onDone() }
                                    },
                                    onOpenCreateTest = { navController.navigate(AppRoutes.CREATE_TEST) }
                                )
                            }

                            composable(
                                route = "${AppRoutes.TESTS_FILTERED}/{filter}",
                                arguments = listOf(navArgument("filter") { type = NavType.StringType })
                            ) { entry ->
                                val filter = entry.arguments?.getString("filter") ?: "ALL"
                                TestSeriesScreen(
                                    lang = lang,
                                    initialCategory = filter,
                                    profile = profile,
                                    seriesList = seriesList,
                                    questions = questions,
                                    customTests = customTests,
                                    attempts = myAttempts,
                                    onStartSeries = startSeriesHandler,
                                    onStartCustomTest = { custom ->
                                        navController.navigate("live_custom_test/${custom.id}")
                                    },
                                    onPurchaseSeries = { series, method, onDone ->
                                        viewModel.purchaseSeries(series, method) { onDone() }
                                    },
                                    onOpenCreateTest = { navController.navigate(AppRoutes.CREATE_TEST) }
                                )
                            }

                            composable(AppRoutes.STUDY) {
                                StudyHubScreen(
                                    lang = lang,
                                    initialFilter = "PYQ",
                                    materials = materials,
                                    currentAffairs = currentAffairs,
                                    onOpenDailyPractice = { navController.navigate(AppRoutes.DAILY_PRACTICE) },
                                    onOpenTimetable = { navController.navigate(AppRoutes.TIMETABLE) }
                                )
                            }

                            composable(
                                route = "${AppRoutes.STUDY_FILTERED}/{filter}",
                                arguments = listOf(navArgument("filter") { type = NavType.StringType })
                            ) { entry ->
                                val filter = entry.arguments?.getString("filter") ?: "PYQ"
                                StudyHubScreen(
                                    lang = lang,
                                    initialFilter = filter,
                                    materials = materials,
                                    currentAffairs = currentAffairs,
                                    onOpenDailyPractice = { navController.navigate(AppRoutes.DAILY_PRACTICE) },
                                    onOpenTimetable = { navController.navigate(AppRoutes.TIMETABLE) }
                                )
                            }

                            composable(AppRoutes.JOBS) {
                                JobAlertsScreen(
                                    lang = lang,
                                    initialFilter = "ALL",
                                    alerts = jobAlerts
                                )
                            }

                            composable(
                                route = "${AppRoutes.JOBS_FILTERED}/{filter}",
                                arguments = listOf(navArgument("filter") { type = NavType.StringType })
                            ) { entry ->
                                val filter = entry.arguments?.getString("filter") ?: "ALL"
                                JobAlertsScreen(
                                    lang = lang,
                                    initialFilter = filter,
                                    alerts = jobAlerts
                                )
                            }

                            composable(AppRoutes.PROFILE) {
                                StudentProfileScreen(
                                    lang = lang,
                                    profile = profile,
                                    isAdmin = isAdmin,
                                    payments = myPayments,
                                    onUpdateProfile = { name, phone, targetExam, qual ->
                                        viewModel.updateProfile(name, phone, targetExam, qual)
                                    },
                                    onToggleLanguage = { viewModel.toggleLanguage() },
                                    onOpenAdmin = { navController.navigate(AppRoutes.ADMIN) },
                                    onOpenDownloadApp = { navController.navigate(AppRoutes.DOWNLOAD_APP) }
                                )
                            }

                            composable(AppRoutes.CREATE_TEST) {
                                CreateTestScreen(
                                    lang = lang,
                                    allQuestions = questions,
                                    onCreateAndStart = { title, examTag, subject, qIds, durMin, neg ->
                                        viewModel.saveCustomTest(title, examTag, subject, qIds, durMin, neg) { created ->
                                            navController.navigate("live_custom_test/${created.id}")
                                        }
                                    }
                                )
                            }

                            composable(AppRoutes.DAILY_PRACTICE) {
                                DailyPracticeScreen(lang = lang, questions = questions)
                            }

                            composable(AppRoutes.TIMETABLE) {
                                StudyTimetableScreen(
                                    lang = lang,
                                    slots = timetable,
                                    onAddSlot = { day, time, sub, topic ->
                                        viewModel.addTimetableSlot(day, time, sub, topic)
                                    },
                                    onToggleSlot = { id, done -> viewModel.toggleTimetableSlot(id, done) },
                                    onDeleteSlot = { id -> viewModel.deleteTimetableSlot(id) }
                                )
                            }

                            composable(AppRoutes.SCORE_CALC) {
                                ScoreAndRankCalculatorScreen(
                                    lang = lang,
                                    initialModeRank = false,
                                    leaderboard = leaderboard,
                                    myAttempts = myAttempts
                                )
                            }

                            composable(AppRoutes.RANK_CALC) {
                                ScoreAndRankCalculatorScreen(
                                    lang = lang,
                                    initialModeRank = true,
                                    leaderboard = leaderboard,
                                    myAttempts = myAttempts
                                )
                            }

                            composable(AppRoutes.LEADERBOARD) {
                                LeaderboardScreen(
                                    lang = lang,
                                    entries = leaderboard,
                                    currentUserId = currentUserId
                                )
                            }

                            composable(AppRoutes.JOIN_US) {
                                JoinUsScreen(
                                    lang = lang,
                                    profile = profile,
                                    myEnquiries = myEnquiries,
                                    onSubmitEnquiry = { name, mob, email, qual, exam, msg, onDone ->
                                        viewModel.submitEnquiry(name, mob, email, qual, exam, msg, onDone)
                                    }
                                )
                            }

                            composable(AppRoutes.ABOUT_US) {
                                AboutAndContactScreen(
                                    lang = lang,
                                    isContactFocus = false,
                                    onOpenJoinUs = { navController.navigate(AppRoutes.JOIN_US) },
                                    onOpenDownloadApp = { navController.navigate(AppRoutes.DOWNLOAD_APP) }
                                )
                            }

                            composable(AppRoutes.CONTACT_US) {
                                AboutAndContactScreen(
                                    lang = lang,
                                    isContactFocus = true,
                                    onOpenJoinUs = { navController.navigate(AppRoutes.JOIN_US) },
                                    onOpenDownloadApp = { navController.navigate(AppRoutes.DOWNLOAD_APP) }
                                )
                            }

                            composable(AppRoutes.NOTIFICATIONS) {
                                NotificationsScreen(lang = lang, notifications = notifications)
                            }

                            composable(AppRoutes.DOWNLOAD_APP) {
                                DownloadAppScreen(lang = lang, releases = releases)
                            }

                            composable(AppRoutes.ADMIN) {
                                AdminPanelScreen(
                                    lang = lang,
                                    isAdmin = isAdmin,
                                    seriesList = seriesList,
                                    questions = questions,
                                    materials = materials,
                                    jobAlerts = jobAlerts,
                                    students = allStudents,
                                    attempts = allAttempts,
                                    enquiries = allEnquiries,
                                    payments = allPayments,
                                    releases = releases,
                                    onSeedStarterContent = { viewModel.seedStarterContent() },
                                    onSaveSeries = { viewModel.saveTestSeries(it) },
                                    onDeleteSeries = { viewModel.deleteTestSeries(it) },
                                    onSaveQuestion = { viewModel.saveQuestion(it) },
                                    onDeleteQuestion = { viewModel.deleteQuestion(it) },
                                    onSaveMaterial = { viewModel.saveStudyMaterial(it) },
                                    onDeleteMaterial = { viewModel.deleteStudyMaterial(it) },
                                    onSaveCurrentAffair = { viewModel.saveCurrentAffair(it) },
                                    onSaveJobAlert = { viewModel.saveJobAlert(it) },
                                    onDeleteJobAlert = { viewModel.deleteJobAlert(it) },
                                    onSendNotification = { viewModel.sendNotification(it) },
                                    onUpdateEnquiry = { id, status, note ->
                                        viewModel.updateEnquiryStatus(id, status, note)
                                    },
                                    onSaveAppRelease = { viewModel.saveAppRelease(it) },
                                    onAddAdminRole = { uid, email, name, role ->
                                        viewModel.addAdminRole(uid, email, name, role)
                                    }
                                )
                            }

                            composable(
                                route = "${AppRoutes.LIVE_TEST}/{seriesId}",
                                arguments = listOf(navArgument("seriesId") { type = NavType.StringType })
                            ) { entry ->
                                val seriesId = entry.arguments?.getString("seriesId") ?: ""
                                val series = seriesList.firstOrNull { it.id == seriesId }
                                val seriesQuestions = questions.filter { it.seriesId == seriesId }
                                if (series == null) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = BrandRoyalBlue)
                                    }
                                } else {
                                    LiveTestPlayerScreen(
                                        lang = lang,
                                        series = series,
                                        questions = seriesQuestions,
                                        leaderboard = leaderboard,
                                        onSubmitAttempt = { s, c, w, u, tm, mm, pct, sec ->
                                            viewModel.submitTestAttempt(s, c, w, u, tm, mm, pct, sec)
                                        },
                                        onExit = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable(
                                route = "live_custom_test/{customId}",
                                arguments = listOf(navArgument("customId") { type = NavType.StringType })
                            ) { entry ->
                                val customId = entry.arguments?.getString("customId") ?: ""
                                val custom = customTests.firstOrNull { it.id == customId }
                                if (custom == null) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = BrandRoyalBlue)
                                    }
                                } else {
                                    val customSeries = TestSeries(
                                        id = custom.id,
                                        title = custom.title,
                                        titleHi = custom.title,
                                        category = "CUSTOM",
                                        examTag = custom.examTag,
                                        durationMinutes = custom.durationMinutes,
                                        marksPerQuestion = 1.0,
                                        negativeMarking = custom.negativeMarking,
                                        questionCount = custom.questionIds.size.toLong(),
                                        paidSeries = false,
                                        published = true
                                    )
                                    val selectedQs = questions.filter { custom.questionIds.contains(it.id) }
                                    LiveTestPlayerScreen(
                                        lang = lang,
                                        series = customSeries,
                                        questions = selectedQs,
                                        leaderboard = leaderboard,
                                        onSubmitAttempt = { s, c, w, u, tm, mm, pct, sec ->
                                            viewModel.submitTestAttempt(s, c, w, u, tm, mm, pct, sec)
                                        },
                                        onExit = { navController.popBackStack() }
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
