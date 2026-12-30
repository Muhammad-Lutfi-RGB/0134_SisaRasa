package com.sisarasa.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sisarasa.app.R
import com.sisarasa.app.SisaRasaApplication
import com.sisarasa.app.data.model.UserDto
import com.sisarasa.app.ui.screens.admin.AdminModerasiScreen
import com.sisarasa.app.ui.screens.auth.LoginScreen
import com.sisarasa.app.ui.screens.auth.RegisterScreen
import com.sisarasa.app.ui.screens.home.HomeScreen
import com.sisarasa.app.ui.screens.koleksi.KoleksiScreen
import com.sisarasa.app.ui.screens.mealplan.MealPlanScreen
import com.sisarasa.app.ui.screens.profile.ProfileScreen
import com.sisarasa.app.ui.screens.resep.MyResepScreen
import com.sisarasa.app.ui.screens.resep.ResepDetailScreen
import com.sisarasa.app.ui.screens.resep.ResepFormScreen
import com.sisarasa.app.ui.viewmodel.*
import kotlinx.coroutines.launch

@Composable
fun SisaRasaNavHost() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as SisaRasaApplication
    val currentUser by app.container.tokenManager.currentUser.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(currentUser?.id, currentRoute) {
        if (currentUser == null) {
            if (currentRoute != null && currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            if (currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER) {
                navController.navigate(Routes.MAIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val startDestination = remember { if (currentUser != null) Routes.MAIN else Routes.LOGIN }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            val vm: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
            LoginScreen(
                viewModel = vm,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            val vm: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
            RegisterScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MAIN) {
            MainShellScreen(
                currentUser = currentUser,
                onResepClick = { id -> navController.navigate(Routes.resepDetail(id)) },
                onCreateResep = { navController.navigate(Routes.resepForm(-1)) },
                onEditResep = { id -> navController.navigate(Routes.resepForm(id)) },
                onProfileClick = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(
            route = Routes.RESEP_DETAIL,
            arguments = listOf(navArgument("resepId") { type = NavType.IntType })
        ) { entry ->
            val resepId = entry.arguments?.getInt("resepId") ?: -1
            val vm: ResepDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ResepDetailScreen(
                resepId = resepId,
                currentUser = currentUser,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.resepForm(id)) }
            )
        }

        composable(
            route = Routes.RESEP_FORM,
            arguments = listOf(
                navArgument("resepId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val resepId = entry.arguments?.getInt("resepId") ?: -1
            val vm: ResepFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ResepFormScreen(
                resepId = resepId,
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            val vm: ProfileViewModel = viewModel(factory = PenyediaViewModel.Factory)
            ProfileScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShellScreen(
    currentUser: UserDto?,
    onResepClick: (Int) -> Unit,
    onCreateResep: () -> Unit,
    onEditResep: (Int) -> Unit,
    onProfileClick: () -> Unit
) {
    val isAdmin = currentUser?.role == "admin"
    val tabs = remember(isAdmin) {
        if (isAdmin) {
            listOf(MainTab.HOME, MainTab.MODERASI, MainTab.MY_RESEP, MainTab.MEAL_PLAN, MainTab.KOLEKSI)
        } else {
            listOf(MainTab.HOME, MainTab.MY_RESEP, MainTab.MEAL_PLAN, MainTab.KOLEKSI)
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showSnackbar: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(tabs) {
        if (selectedTab !in tabs) selectedTab = MainTab.HOME
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            when (selectedTab) {
                                MainTab.HOME -> R.string.app_name
                                MainTab.MODERASI -> R.string.title_moderasi
                                MainTab.MY_RESEP -> R.string.title_my_resep
                                MainTab.MEAL_PLAN -> R.string.title_meal_plan
                                MainTab.KOLEKSI -> R.string.title_koleksi
                            }
                        )
                    )
                },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = stringResource(R.string.cd_profile)
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                        label = {
                            Text(
                                text = tab.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                MainTab.HOME -> {
                    val vm: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
                    HomeScreen(
                        viewModel = vm,
                        onResepClick = onResepClick,
                        onShowSnackbar = showSnackbar
                    )
                }
                MainTab.MODERASI -> {
                    val vm: AdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
                    AdminModerasiScreen(
                        viewModel = vm,
                        onResepClick = onResepClick,
                        onShowSnackbar = showSnackbar
                    )
                }
                MainTab.MY_RESEP -> {
                    val vm: MyResepViewModel = viewModel(factory = PenyediaViewModel.Factory)
                    MyResepScreen(
                        viewModel = vm,
                        onResepClick = onResepClick,
                        onCreateClick = onCreateResep,
                        onEditClick = onEditResep,
                        onShowSnackbar = showSnackbar
                    )
                }
                MainTab.MEAL_PLAN -> {
                    val vm: MealPlanViewModel = viewModel(factory = PenyediaViewModel.Factory)
                    MealPlanScreen(
                        viewModel = vm,
                        onResepClick = onResepClick,
                        onShowSnackbar = showSnackbar
                    )
                }
                MainTab.KOLEKSI -> {
                    val vm: KoleksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
                    KoleksiScreen(
                        viewModel = vm,
                        onResepClick = onResepClick,
                        onShowSnackbar = showSnackbar
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab): ImageVector = when (tab) {
    MainTab.HOME -> Icons.Default.Home
    MainTab.MODERASI -> Icons.Default.AdminPanelSettings
    MainTab.MY_RESEP -> Icons.AutoMirrored.Filled.MenuBook
    MainTab.MEAL_PLAN -> Icons.Default.CalendarMonth
    MainTab.KOLEKSI -> Icons.Default.Bookmark
}