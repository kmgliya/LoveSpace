package com.example.love.navigation

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.love.data.local.AppDatabase
import com.example.love.data.local.entity.CoupleEntity
import com.example.love.data.local.entity.CompletedTaskEntity
import com.example.love.data.local.entity.UserEntity
import com.example.love.data.model.RelationshipStage
import com.example.love.data.model.UserProfile
import com.example.love.data.model.UserTestResult
import com.example.love.data.repository.*
import com.example.love.data.network.NetworkMonitor
import com.example.love.data.preferences.*
import com.example.love.ui.auth.*
import com.example.love.ui.couple.*
import com.example.love.ui.daily.DailyQuestionScreen
import com.example.love.ui.home.*
import com.example.love.ui.chat.ChatScreen
import com.example.love.ui.chat.ChatViewModel
import com.example.love.ui.screens.TendernessVaultScreen
import com.example.love.ui.main.*
import com.example.love.ui.theme.LocalAppTheme
import com.example.love.ui.theme.darkTheme
import com.example.love.ui.theme.lightTheme
import com.example.love.ui.date.*
import com.example.love.ui.onboarding.OnboardingScreen
import com.example.love.ui.splash.SplashScreen
import com.example.love.ui.progress.ProgressScreen
import com.example.love.ui.program.ProgramScreen
import com.example.love.ui.test.*
import com.example.love.ui.screens.WidgetSettingsScreen
import com.example.love.ui.screens.JarWidgetSettingsScreen
import com.example.love.ui.screens.TendernessJarScreen
import com.example.love.ui.screens.DateHistoryScreen
import com.example.love.ui.screens.BackgroundSelectionScreen
import com.example.love.data.model.DateInvite
import com.example.love.data.model.DateInviteStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val INVITE_CODE = "inviteCode"
private const val STAGE = "stage"
private const val WIDGET_TYPE = "widgetType"

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REGISTER_WITH_INVITE = "register/{$INVITE_CODE}"
    const val POST_LOGIN = "post_login"
    const val NO_COUPLE = "no_couple"
    const val ENTER_INVITE_CODE = "enter_invite_code"
    const val INVITATION_LANDING = "invitation_landing/{$INVITE_CODE}"
    const val INVITE = "invite/{$INVITE_CODE}"
    const val MAIN = "main"
    const val PARTNER_CODE = "partner_code"
    const val TEST_INTRO = "test_intro"
    const val TEST_QUESTIONS = "test_questions"
    const val TEST_WAITING = "test_waiting"
    const val TEST_RESULT = "test_result"
    const val PROGRAM_STAGE = "program/{$STAGE}"
    const val PROGRESS = "progress"
    const val DAILY = "daily"
    const val WIDGET_DETAIL = "widget_detail/{$WIDGET_TYPE}"
    const val WIDGET_CALENDAR = "widget_calendar"
    const val WIDGET_JAR = "widget_jar"
    const val TENDERNESS_JAR = "tenderness_jar"
    const val TENDERNESS_VAULT = "tenderness_vault"
    const val NOTIFICATIONS = "notifications"
    const val DATE_CALENDAR = "dateCalendar"
    const val DATE_PLAN = "datePlan"
    const val DATE_HISTORY = "dateHistory"
    const val ANNIVERSARY = "anniversary"
    const val BACKGROUND_SELECTION = "background_selection"

    fun invitationLanding(inviteCode: String) = "invitation_landing/$inviteCode"
    fun invite(inviteCode: String) = "invite/$inviteCode"
    fun registerWithInvite(inviteCode: String) = "register/$inviteCode"
    fun widgetDetail(type: RomanticWidgetType) = "widget_detail/${type.name}"
    fun programStage(stage: RelationshipStage) = "program/${stage.name}"
}


@Composable
fun AppNavGraph(
    initialInviteCode: String? = null,
    openDailyQuestion: Boolean = false
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val authRepository = AuthRepository()
    val coupleRepository = CoupleRepository()
    val networkMonitor = remember { NetworkMonitor(context) }
    val isOnline by networkMonitor.isOnline.collectAsState(initial = true)
    var pendingDaily by remember(openDailyQuestion) { mutableStateOf(openDailyQuestion) }

    // ── ГЛОБАЛЬНОЕ СОСТОЯНИЕ ТЕМЫ ─────────────────────────────────────────────
    // darkMode живёт здесь — единый источник правды для всего приложения.
    // ProfileScreen читает его через LocalAppTheme и меняет через onThemeChange.
    // HomeScreen и все остальные экраны получают тему автоматически через провайдер.
    var darkMode by remember { mutableStateOf(true) }
    val appTheme = if (darkMode) darkTheme() else lightTheme()
    // ─────────────────────────────────────────────────────────────────────────

    LaunchedEffect(navController.currentBackStackEntry, pendingDaily) {
        if (pendingDaily && navController.currentBackStackEntry?.destination?.route == Routes.MAIN) {
            pendingDaily = false
            navController.navigate(Routes.DAILY)
        }
    }

    val effectiveStart = if (initialInviteCode != null) Routes.invitationLanding(initialInviteCode) else Routes.SPLASH

    // CompositionLocalProvider оборачивает ВСЁ — тема доступна на любом экране
    CompositionLocalProvider(LocalAppTheme provides appTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = effectiveStart,
                enterTransition = {
                    if (targetState.destination.route in listOf(Routes.WIDGET_CALENDAR, Routes.WIDGET_JAR))
                        EnterTransition.None
                    else fadeIn(animationSpec = tween(220))
                },
                exitTransition = {
                    if (initialState.destination.route in listOf(Routes.WIDGET_CALENDAR, Routes.WIDGET_JAR))
                        ExitTransition.None
                    else fadeOut(animationSpec = tween(220))
                },
                popEnterTransition = {
                    if (targetState.destination.route in listOf(Routes.WIDGET_CALENDAR, Routes.WIDGET_JAR))
                        EnterTransition.None
                    else fadeIn(animationSpec = tween(220))
                },
                popExitTransition = {
                    if (initialState.destination.route in listOf(Routes.WIDGET_CALENDAR, Routes.WIDGET_JAR))
                        ExitTransition.None
                    else fadeOut(animationSpec = tween(220))
                }
            ) {
                authNavGraph(navController, context, authRepository, coupleRepository)
                // Передаём darkMode и колбэк изменения в mainNavGraph
                mainNavGraph(navController, context, authRepository, coupleRepository, isOnline, darkMode) { darkMode = it }
                testNavGraph(navController, context, authRepository, coupleRepository, isOnline)
                featuresNavGraph(navController, context, authRepository, coupleRepository)
            }

            if (!isOnline) NoInternetBanner()
        }
    }
}


fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    context: Context,
    authRepository: AuthRepository,
    coupleRepository: CoupleRepository
) {
    composable(Routes.SPLASH) {
        val settingsRepo = remember { SettingsRepository(context) }
        val onboardingSeen by settingsRepo.onboardingSeen.collectAsState(initial = false)
        SplashScreen()
        LaunchedEffect(Unit) {
            delay(2500L)
            if (!onboardingSeen) {
                navController.navigate(Routes.ONBOARDING) { popUpTo(Routes.SPLASH) { inclusive = true } }
            } else {
                val user = authRepository.currentUser
                navController.navigate(if (user != null) Routes.POST_LOGIN else Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }
    }

    composable(Routes.ONBOARDING) {
        val settingsRepo = remember { SettingsRepository(context) }
        val scope = rememberCoroutineScope()
        OnboardingScreen(onFinish = {
            scope.launch {
                settingsRepo.setOnboardingSeen(true)
                navController.navigate(
                    if (authRepository.currentUser != null) Routes.POST_LOGIN else Routes.LOGIN
                ) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            }
        })
    }

    composable(Routes.LOGIN) {
        val authViewModel: AuthViewModel = viewModel()
        val state by authViewModel.uiState.collectAsState(initial = AuthViewModel.AuthUiState.Idle)
        LaunchedEffect(state) {
            if (state is AuthViewModel.AuthUiState.Success) {
                authViewModel.clearState()
                navController.navigate(Routes.POST_LOGIN) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
        }
        LoginScreen(
            onLogin = { email, pass -> authViewModel.login(email, pass) },
            onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            isLoading = state is AuthViewModel.AuthUiState.Loading,
            errorMessage = (state as? AuthViewModel.AuthUiState.Error)?.message
        )
    }

    composable(Routes.REGISTER) {
        val authViewModel: AuthViewModel = viewModel()
        val state by authViewModel.uiState.collectAsState(initial = AuthViewModel.AuthUiState.Idle)
        LaunchedEffect(state) {
            if (state is AuthViewModel.AuthUiState.Success) {
                authViewModel.clearState()
                navController.navigate(Routes.POST_LOGIN) { popUpTo(Routes.REGISTER) { inclusive = true } }
            }
        }
        RegisterScreen(
            onRegister = { email, pass -> authViewModel.register(email, pass) },
            onNavigateToLogin = { navController.popBackStack() },
            isLoading = state is AuthViewModel.AuthUiState.Loading,
            errorMessage = (state as? AuthViewModel.AuthUiState.Error)?.message
        )
    }

    composable(Routes.POST_LOGIN) {
        var error by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(Unit) {
            val user = authRepository.currentUser ?: run {
                navController.navigate(Routes.LOGIN) { popUpTo(Routes.POST_LOGIN) { inclusive = true } }
                return@LaunchedEffect
            }
            error = null
            val result = withTimeoutOrNull(20_000L) {
                runCatching {
                    val settingsRepo = SettingsRepository(context)
                    val profileRepo = UserProfileRepository()
                    val remoteProfile = profileRepo.ensureUserProfile(user.uid, user.email).getOrNull()
                    if (remoteProfile != null) {
                        settingsRepo.setProfilePrefs(
                            ProfilePrefs(remoteProfile.displayName, remoteProfile.about, remoteProfile.funFact, remoteProfile.avatarEmoji)
                        )
                    }
                    val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull()
                    if (couple == null) {
                        navController.navigate(Routes.NO_COUPLE) { popUpTo(Routes.POST_LOGIN) { inclusive = true } }
                    } else {
                        val testRepo = TestResultRepository()
                        val myResult = testRepo.getTestResult(user.uid).getOrNull()
                        if (myResult != null) {
                            val partnerId = if (user.uid == couple.partner1Id) couple.partner2Id else couple.partner1Id
                            val partnerResult = partnerId?.let { testRepo.getTestResult(it).getOrNull() }
                            val stage = if (partnerId == null || partnerResult == null)
                                TestRepository.calculateStage(myResult.answers)
                            else
                                TestRepository.calculateStageFromBothPartners(myResult.answers, partnerResult.answers)

                            withContext(Dispatchers.IO) {
                                val db = AppDatabase.getInstance(context)
                                db.coupleDao().insert(CoupleEntity(couple.id, stage.name, couple.createdAt))
                                val userDao = db.userDao()
                                if (userDao.getById(user.uid) != null) userDao.updateSoloStage(user.uid, stage.name)
                                else userDao.insert(UserEntity(user.uid, user.email ?: "", couple.id, stage.name))
                            }
                        }
                        navController.navigate(Routes.MAIN) { popUpTo(Routes.POST_LOGIN) { inclusive = true } }
                    }
                }.onFailure { error = "Ошибка загрузки данных." }
            }
            if (result == null) error = "Тайм-аут загрузки."
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Text(text = error ?: "Загрузка...", modifier = Modifier.padding(top = 16.dp))
            }
        }
    }

    composable(
        route = Routes.REGISTER_WITH_INVITE,
        arguments = listOf(navArgument(INVITE_CODE) { type = NavType.StringType })
    ) { backStackEntry ->
        val inviteCode = backStackEntry.arguments?.getString(INVITE_CODE) ?: ""
        val authViewModel: AuthViewModel = viewModel()
        val state by authViewModel.uiState.collectAsState(initial = AuthViewModel.AuthUiState.Idle)
        var joinError by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(state) {
            if (state is AuthViewModel.AuthUiState.Loading) joinError = null
            if (state is AuthViewModel.AuthUiState.Success) {
                authViewModel.clearState()
                val uid = authRepository.currentUser?.uid ?: return@LaunchedEffect
                coupleRepository.joinCouple(inviteCode, uid)
                    .onSuccess { navController.navigate(Routes.MAIN) { popUpTo(Routes.LOGIN) { inclusive = true } } }
                    .onFailure { joinError = "Не удалось присоединиться по коду." }
            }
        }
        RegisterScreen(
            onRegister = { email, pass -> authViewModel.register(email, pass) },
            onNavigateToLogin = { navController.popBackStack() },
            isLoading = state is AuthViewModel.AuthUiState.Loading,
            errorMessage = (state as? AuthViewModel.AuthUiState.Error)?.message ?: joinError
        )
    }

    composable(Routes.NO_COUPLE) {
        val scope = rememberCoroutineScope()
        var isCreating by remember { mutableStateOf(false) }
        val user = authRepository.currentUser
        fun createAndGo() {
            if (user == null) return
            isCreating = true
            scope.launch {
                coupleRepository.createCouple(user.uid)
                    .onSuccess { newCouple ->
                        navController.navigate(Routes.invite(newCouple.inviteCode)) {
                            popUpTo(Routes.NO_COUPLE) { inclusive = true }
                        }
                    }
                    .onFailure { isCreating = false }
            }
        }
        CreateOrJoinScreen(
            onCreatePair = { createAndGo() },
            onEnterInviteCode = { navController.navigate(Routes.ENTER_INVITE_CODE) },
            onTakeTestAlone = { createAndGo() },
            isLoading = isCreating
        )
    }

    composable(Routes.ENTER_INVITE_CODE) {
        val scope = rememberCoroutineScope()
        var isJoining by remember { mutableStateOf(false) }
        JoinByCodeScreen(
            onJoin = { code ->
                val uid = authRepository.currentUser?.uid ?: return@JoinByCodeScreen
                isJoining = true
                scope.launch {
                    coupleRepository.joinCouple(code.trim(), uid)
                        .onSuccess { navController.navigate(Routes.MAIN) { popUpTo(Routes.NO_COUPLE) { inclusive = true } } }
                        .onFailure { isJoining = false }
                }
            },
            onBack = { navController.popBackStack() },
            isLoading = isJoining
        )
    }

    composable(
        route = Routes.INVITATION_LANDING,
        arguments = listOf(navArgument(INVITE_CODE) { type = NavType.StringType })
    ) { backStackEntry ->
        val code = backStackEntry.arguments?.getString(INVITE_CODE)
        InvitationLandingScreen(
            inviteCode = code,
            onAcceptAndRegister = {
                if (code != null) navController.navigate(Routes.registerWithInvite(code)) {
                    popUpTo(Routes.invitationLanding(code)) { inclusive = true }
                } else navController.navigate(Routes.REGISTER)
            }
        )
    }

    composable(
        route = Routes.INVITE,
        arguments = listOf(navArgument(INVITE_CODE) { type = NavType.StringType })
    ) { backStackEntry ->
        val code = backStackEntry.arguments?.getString(INVITE_CODE) ?: ""
        InviteScreen(
            inviteCode = code,
            onStartTest = { navController.navigate(Routes.TEST_INTRO) },
            onShare = { }
        )
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ГЛАВНЫЙ ЭКРАН — принимает darkMode и onThemeChange
// ══════════════════════════════════════════════════════════════════════════════
fun NavGraphBuilder.mainNavGraph(
    navController: NavHostController,
    context: Context,
    authRepository: AuthRepository,
    coupleRepository: CoupleRepository,
    isOnline: Boolean,
    // ↓ два новых параметра для синхронизации темы
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    composable(Routes.MAIN) {
        val scope = rememberCoroutineScope()
        val leaveRepo = remember { LeaveCoupleRepository() }
        val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(context))
        val homeState by homeViewModel.uiState.collectAsState()
        var selectedTab by remember { mutableIntStateOf(0) }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(homeState.isPulseLow) {
            if (homeState.isPulseLow && homeState.daysSinceActivity > 0) {
                snackbarHostState.showSnackbar(
                    message = "✦ Ваше созвездие гаснет — зайдите в программу и зажгите звезду",
                    duration = SnackbarDuration.Long
                )
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            MainWithFooter(
                modifier = Modifier.padding(paddingValues),
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                content = { tab ->
                    when (tab) {
                        0 -> HomeScreen(
                            state = homeState,
                            onPrimaryAction = {
                                when (homeState.primaryCta) {
                                    HomeViewModel.PrimaryCta.TAKE_TEST -> navController.navigate(Routes.TEST_INTRO)
                                    HomeViewModel.PrimaryCta.CONTINUE_PROGRAM -> {
                                        val stage = homeState.stage
                                        if (stage != null) navController.navigate(Routes.programStage(stage))
                                        else navController.navigate(Routes.PROGRESS)
                                    }
                                }
                            },
                            onOpenTodayTask = {
                                val stage = homeState.stage
                                if (stage != null) navController.navigate(Routes.programStage(stage))
                                else navController.navigate(Routes.PROGRESS)
                            },
                            onOpenPartnerCode = { navController.navigate(Routes.PARTNER_CODE) },
                            onMoodSelected = { mood ->
                                scope.launch {
                                    val user = authRepository.currentUser ?: return@launch
                                    val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@launch
                                    homeViewModel.saveMood(couple.id, user.uid, mood)
                                }
                            },
                            onProgress = {
                                val stage = homeState.stage
                                if (stage != null) navController.navigate(Routes.programStage(stage))
                                else navController.navigate(Routes.PROGRESS)
                            },
                            onOpenWidget = { type ->
                                when (type) {
                                    RomanticWidgetType.Calendar -> navController.navigate(Routes.WIDGET_CALENDAR)
                                    RomanticWidgetType.Jar -> navController.navigate(Routes.WIDGET_JAR)
                                    else -> navController.navigate(Routes.widgetDetail(type))
                                }
                            },
                            onOpenDateCalendar = { navController.navigate(Routes.DATE_CALENDAR) },
                            onDailyQuestion = { navController.navigate(Routes.DAILY) },
                            onRetest = { navController.navigate(Routes.TEST_INTRO) },
                            onLeaveCouple = {
                                scope.launch {
                                    val user = authRepository.currentUser ?: return@launch
                                    val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@launch
                                    LeaveCoupleRepository().leaveCouple(context, couple.id, user.uid)
                                    authRepository.signOut()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(Routes.LOGIN)
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onRetry = { homeViewModel.refresh() },
                            isOnline = isOnline
                        )

                        1 -> {
                            val chatViewModel: ChatViewModel = viewModel()
                            val chatState by chatViewModel.uiState.collectAsState()
                            ChatScreen(
                                state = chatState,
                                onSendMessage = { text -> chatViewModel.sendMessage(text) },
                                onInvitePartner = { navController.navigate(Routes.PARTNER_CODE) },
                                onOpenTendernessVault = { navController.navigate(Routes.TENDERNESS_VAULT) },
                                onOpenProgress = { navController.navigate(Routes.PROGRESS) },
                                onRetry = { chatViewModel.refresh() }
                            )
                        }

                        2 -> {
                            ProgressScreen(
                                onBack = { selectedTab = 0 },
                                currentStageFromApp = homeState.stage,
                                onOpenProgram = { stage -> navController.navigate(Routes.programStage(stage)) }
                            )
                        }

                        3 -> {
                            val user = authRepository.currentUser
                            val settingsRepo = remember { SettingsRepository(context) }
                            val profilePrefs by settingsRepo.profilePrefs.collectAsState(initial = ProfilePrefs())
                            val profileRepo = remember { UserProfileRepository() }
                            // ↓ ProfileScreen больше НЕ управляет darkMode сам —
                            //   он получает его снаружи и сообщает об изменении наверх
                            ProfileScreen(
                                isLoggedIn = user != null,
                                email = user?.email,
                                isOnline = isOnline,
                                profile = profilePrefs,
                                onProfileChange = { updated ->
                                    scope.launch {
                                        settingsRepo.setProfilePrefs(updated)
                                        val uid = authRepository.currentUser?.uid ?: return@launch
                                        profileRepo.setUserProfile(
                                            UserProfile(uid, user?.email, updated.displayName, updated.about, updated.funFact, updated.avatarEmoji)
                                        )
                                    }
                                },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenAnniversary = { navController.navigate(Routes.ANNIVERSARY) },
                                onOpenBackgroundSettings = { navController.navigate(Routes.BACKGROUND_SELECTION) { launchSingleTop = true } },
                                onProgress = { navController.navigate(Routes.PROGRESS) },
                                onRetest = { navController.navigate(Routes.TEST_INTRO) },
                                onLeaveCouple = { },
                                onSignOut = {
                                    authRepository.signOut()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(Routes.LOGIN)
                                        launchSingleTop = true
                                    }
                                },
                                // ↓ НОВЫЕ параметры — пробрасываем тему снаружи
                                darkMode = darkMode,
                                onThemeChange = onThemeChange
                            )
                        }
                    }
                }
            )
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ТЕСТЫ
// ══════════════════════════════════════════════════════════════════════════════
fun NavGraphBuilder.testNavGraph(
    navController: NavHostController,
    context: Context,
    authRepository: AuthRepository,
    coupleRepository: CoupleRepository,
    isOnline: Boolean
) {
    composable(Routes.TEST_INTRO) {
        TestIntroScreen(onStartTest = { navController.navigate(Routes.TEST_QUESTIONS) }, isOnline = isOnline)
    }

    composable(Routes.TEST_QUESTIONS) {
        val scope = rememberCoroutineScope()
        val testResultRepository = TestResultRepository()
        TestQuestionsScreen(
            questions = TestRepository.getQuestions(),
            onComplete = { answers ->
                scope.launch {
                    val user = authRepository.currentUser ?: return@launch
                    val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@launch
                    testResultRepository.saveTestResult(UserTestResult(user.uid, couple.id, answers))
                    val stage = TestRepository.calculateStage(answers)
                    coupleRepository.saveCoupleStage(couple.id, stage)
                    withContext(Dispatchers.IO) {
                        AppDatabase.getInstance(context).coupleDao().insert(CoupleEntity(couple.id, stage.name, couple.createdAt))
                    }
                    navController.navigate(Routes.MAIN) { popUpTo(Routes.TEST_QUESTIONS) { inclusive = true } }
                }
            }
        )
    }

    composable(Routes.TEST_WAITING) {
        LaunchedEffect(Unit) {
            val user = authRepository.currentUser ?: return@LaunchedEffect
            val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@LaunchedEffect
            val partnerId = if (user.uid == couple.partner1Id) couple.partner2Id else couple.partner1Id
            val testResultRepository = TestResultRepository()
            while (true) {
                delay(3000)
                if (partnerId != null && testResultRepository.getTestResult(partnerId).getOrNull() != null) {
                    navController.navigate(Routes.TEST_RESULT) { popUpTo(Routes.TEST_WAITING) { inclusive = true } }
                    break
                }
            }
        }
        WaitingPartnerScreen(onPartnerCompleted = {})
    }

    composable(Routes.TEST_RESULT) {
        var stage by remember { mutableStateOf<RelationshipStage?>(null) }
        LaunchedEffect(Unit) {
            val user = authRepository.currentUser ?: return@LaunchedEffect
            val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@LaunchedEffect
            val myResult = TestResultRepository().getTestResult(user.uid).getOrNull() ?: return@LaunchedEffect
            val s = TestRepository.calculateStage(myResult.answers)
            stage = s
            coupleRepository.saveCoupleStage(couple.id, s)
            withContext(Dispatchers.IO) {
                AppDatabase.getInstance(context).coupleDao().insert(CoupleEntity(couple.id, s.name, couple.createdAt))
            }
            navController.navigate(Routes.MAIN) { popUpTo(Routes.TEST_RESULT) { inclusive = true } }
        }
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    }

    composable(
        route = Routes.PROGRAM_STAGE,
        arguments = listOf(navArgument(STAGE) { type = NavType.StringType })
    ) { backStackEntry ->
        val stageName = backStackEntry.arguments?.getString(STAGE)
        val stage = stageName?.let { name -> RelationshipStage.entries.find { it.name == name } }
        val program = stage?.let { ProgramRepository.getProgramForStage(it) }
        if (program != null) {
            val scope = rememberCoroutineScope()
            ProgramScreen(
                program = program,
                onBack = { navController.popBackStack() },
                onSaveProgress = { completed, allCompleted ->
                    scope.launch {
                        val user = authRepository.currentUser ?: return@launch
                        val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@launch
                        val targetStage = if (allCompleted && program.toStage != program.fromStage) program.toStage else program.fromStage
                        withContext(Dispatchers.IO) {
                            val db = AppDatabase.getInstance(context)
                            completed.forEachIndexed { index, isDone ->
                                if (!isDone) return@forEachIndexed
                                val taskId = "${program.fromStage.name}_$index"
                                db.completedTaskDao().insert(CompletedTaskEntity(coupleId = couple.id, taskId = taskId, completedBy = user.uid, completedAt = System.currentTimeMillis()))
                            }
                        }
                        coupleRepository.touchCoupleActivity(couple.id)
                        coupleRepository.saveCoupleStage(couple.id, targetStage)
                        withContext(Dispatchers.IO) {
                            AppDatabase.getInstance(context).coupleDao().insert(CoupleEntity(couple.id, targetStage.name, couple.createdAt))
                        }
                        navController.navigate(Routes.MAIN) { popUpTo(Routes.MAIN) { inclusive = true } }
                    }
                }
            )
        } else {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text(
                    text = if (stage == RelationshipStage.HARMONY) "✦ Лебедь — финальное созвездие" else "Сначала пройдите тест",
                    color = androidx.compose.ui.graphics.Color.White
                )
            }
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ФИЧИ И ДОП. ЭКРАНЫ
// ══════════════════════════════════════════════════════════════════════════════
fun NavGraphBuilder.featuresNavGraph(
    navController: NavHostController,
    context: Context,
    authRepository: AuthRepository,
    coupleRepository: CoupleRepository
) {
    composable(Routes.WIDGET_CALENDAR) { WidgetSettingsScreen(onBack = { navController.popBackStack() }) }

    composable(Routes.WIDGET_JAR) {
        JarWidgetSettingsScreen(onBack = { navController.popBackStack() }, onOpenJar = { navController.navigate(Routes.TENDERNESS_JAR) })
    }

    composable(Routes.TENDERNESS_JAR) { TendernessJarScreen(onBack = { navController.popBackStack() }) }
    composable(Routes.TENDERNESS_VAULT) { TendernessVaultScreen(onBack = { navController.popBackStack() }) }

    composable(
        route = Routes.WIDGET_DETAIL,
        arguments = listOf(navArgument(WIDGET_TYPE) { type = NavType.StringType })
    ) { backStackEntry ->
        val rawType = backStackEntry.arguments?.getString(WIDGET_TYPE)
        val widgetType = rawType?.let { runCatching { RomanticWidgetType.valueOf(it) }.getOrNull() } ?: RomanticWidgetType.Calendar
        RomanticWidgetDetailScreen(type = widgetType, onBack = { navController.popBackStack() }, onOpenDailyQuestion = { navController.navigate(Routes.DAILY) })
    }

    composable(Routes.NOTIFICATIONS) {
        val settingsRepo = remember { SettingsRepository(context) }
        val prefs by settingsRepo.notificationPrefs.collectAsState(initial = NotificationPrefs())
        val scope = rememberCoroutineScope()
        NotificationsScreen(prefs = prefs, onPrefsChange = { scope.launch { settingsRepo.setNotificationPrefs(it) } }, onBack = { navController.popBackStack() })
    }

    composable(Routes.BACKGROUND_SELECTION) {
        BackgroundSelectionScreen(onBack = { navController.popBackStack() }, onApply = { navController.popBackStack() })
    }

    composable(Routes.PARTNER_CODE) {
        val scope = rememberCoroutineScope()
        var myCode by remember { mutableStateOf("") }
        LaunchedEffect(Unit) {
            val user = authRepository.currentUser ?: return@LaunchedEffect
            val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull()
            myCode = couple?.inviteCode ?: ""
        }
        PartnerCodeScreen(myCode = myCode, onBack = { navController.popBackStack() }, onSendCode = { }, onConnect = { code ->
            scope.launch {
                val uid = authRepository.currentUser?.uid ?: return@launch
                coupleRepository.joinCouple(code.trim(), uid).onSuccess {
                    navController.navigate(Routes.MAIN) { popUpTo(Routes.PARTNER_CODE) { inclusive = true } }
                }
            }
        })
    }

    composable(Routes.PROGRESS) {
        ProgressScreen(onBack = { navController.popBackStack() }, onOpenProgram = { stage -> navController.navigate(Routes.programStage(stage)) })
    }

    composable(Routes.DAILY) { DailyQuestionScreen(onBack = { navController.popBackStack() }) }

    composable(Routes.DATE_CALENDAR) {
        DateCalendarScreen(
            onBack = { navController.popBackStack() },
            onPlanNewDate = { navController.navigate(Routes.DATE_PLAN) },
            onOpenHistory = { navController.navigate(Routes.DATE_HISTORY) }
        )
    }

    composable(Routes.DATE_HISTORY) { DateHistoryScreen(onBack = { navController.popBackStack() }) }
    composable(Routes.ANNIVERSARY) { AnniversaryScreen(onBack = { navController.popBackStack() }) }

    composable(Routes.DATE_PLAN) {
        val scope = rememberCoroutineScope()
        val dateRepo = remember { DateInviteRepository() }
        var lastInvite by remember { mutableStateOf<DateInvite?>(null) }
        var showSuccess by remember { mutableStateOf(false) }
        if (showSuccess && lastInvite != null) {
            InvitationSentScreen(invite = lastInvite!!, onBack = { showSuccess = false }, onOk = { navController.popBackStack() }, onBackToCalendar = { navController.popBackStack() })
        } else {
            PlanDateScreen(
                onBack = { navController.popBackStack() },
                onSendInvite = { title, dateText, timeText, moodText ->
                    scope.launch {
                        val user = authRepository.currentUser ?: return@launch
                        val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull() ?: return@launch
                        val inviteId = dateRepo.createInvite(DateInvite("", couple.id, user.uid, title, dateText, timeText, moodText, DateInviteStatus.PENDING)).getOrNull() ?: return@launch
                        dateRepo.getInvite(inviteId).onSuccess { lastInvite = it; showSuccess = true }
                    }
                }
            )
        }
    }
}


@Composable
private fun NoInternetBanner() {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.errorContainer, tonalElevation = 4.dp) {
        Text(text = "Нет подключения к интернету", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
    }
}