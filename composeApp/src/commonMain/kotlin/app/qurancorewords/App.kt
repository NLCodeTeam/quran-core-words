package app.qurancorewords

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import app.qurancorewords.data.AppSettings
import app.qurancorewords.data.ImportState
import app.qurancorewords.ui.components.QcwButton
import app.qurancorewords.ui.components.QcwTopBar
import app.qurancorewords.ui.theme.QcwTheme

private data class TopLevelRoute<T : Any>(
    val route: T,
    val label: String,
    val icon: ImageVector,
)

private val topLevelRoutes = listOf(
    TopLevelRoute(HomeGraph, "Главная", Icons.Filled.Home),
    TopLevelRoute(CatalogGraph, "Словарь", Icons.AutoMirrored.Filled.MenuBook),
    TopLevelRoute(NamesGraph, "Имена", Icons.Filled.Star),
    TopLevelRoute(QuizGraph, "Опрос", Icons.Filled.Quiz),
    TopLevelRoute(SettingsGraph, "Настройки", Icons.Filled.Settings),
)

@Composable
fun App(container: AppContainer) {
    val settings by container.settingsRepository.settings
        .collectAsState(initial = AppSettings())
    val importState by container.wordRepository.importState.collectAsState()

    LaunchedEffect(Unit) {
        container.wordRepository.ensureImported()
    }
    LaunchedEffect(settings.remindersEnabled, settings.reminderHour, settings.reminderMinute) {
        if (settings.remindersEnabled) {
            container.reminderScheduler.scheduleDaily(settings.reminderHour, settings.reminderMinute)
        }
    }

    QcwTheme(themeMode = settings.theme) {
        androidx.compose.material3.Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        ) {
            when (val state = importState) {
                is ImportState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is ImportState.Error -> Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Ошибка инициализации",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = state.message,
                        modifier = Modifier.padding(top = 16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                is ImportState.Ready -> AppScaffold(container)
            }
        }
    }
}

@Composable
private fun AppScaffold(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isRootTopLevel = currentDestination.isLeafRoute(Home) ||
        currentDestination.isLeafRoute(Catalog) ||
        currentDestination.isLeafRoute(Names) ||
        currentDestination.isLeafRoute(Quiz) ||
        currentDestination.isLeafRoute(Settings)
    val isStudy = currentDestination.isLeafRoute(Study)
    val showPrimaryNavigation = isRootTopLevel || isStudy
    val isHome = currentDestination?.hasRoute(Home::class) != false
    val title = when {
        currentDestination?.hasRoute(Catalog::class) == true -> "Словарь"
        currentDestination?.hasRoute(Quiz::class) == true -> "Опрос"
        currentDestination?.hasRoute(Settings::class) == true -> "Настройки"
        currentDestination?.hasRoute(Study::class) == true -> "Обучение"
        currentDestination?.hasRoute(WordDetail::class) == true -> "Слово"
        currentDestination?.hasRoute(WordReferences::class) == true -> "Аяты со словом"
        currentDestination?.hasRoute(Names::class) == true -> "99 имён Аллаха"
        currentDestination?.hasRoute(Statistics::class) == true -> "Статистика"
        currentDestination?.hasRoute(CardProgress::class) == true -> "Прогресс карточек"
        currentDestination?.hasRoute(About::class) == true -> "О приложении"
        else -> ""
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (container.isDesktopPlatform) {
                    Modifier.onPreviewKeyEvent { event ->
                        if (event.key == Key.Escape && event.type == KeyEventType.KeyDown) {
                            navController.popBackStack()
                        } else {
                            false
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        val compact = maxWidth < 600.dp && !container.isTv && !container.isDesktopPlatform
        Column(Modifier.fillMaxSize()) {
            if (!isHome && !isRootTopLevel) {
                QcwTopBar(
                    title = title,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navigateTopLevel(navController, Home)
                        }
                    },
                )
            }
            if (showPrimaryNavigation && compact) {
                Box(Modifier.weight(1f)) {
                    AppNavigation(navController, container)
                }
                BottomBar(navController)
            } else if (showPrimaryNavigation) {
                Row(Modifier.weight(1f)) {
                    SideRail(navController)
                    Box(Modifier.weight(1f)) {
                        AppNavigation(navController, container)
                    }
                }
            } else {
                Box(Modifier.weight(1f)) {
                    AppNavigation(navController, container)
                }
            }
        }
    }
}

@Composable
private fun BottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    NavigationBar {
        topLevelRoutes.forEach { item ->
            NavigationBarItem(
                selected = currentDestination.isInGraph(item.route),
                onClick = { navigateTopLevel(navController, item.route) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label, fontSize = 10.sp, maxLines = 1) },
            )
        }
    }
}

@Composable
private fun SideRail(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    NavigationRail {
        topLevelRoutes.forEach { item ->
            NavigationRailItem(
                selected = currentDestination.isInGraph(item.route),
                onClick = { navigateTopLevel(navController, item.route) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label) },
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}

private fun NavDestination?.isLeafRoute(route: Any): Boolean =
    this?.hasRoute(route::class) == true

private fun NavDestination?.isInGraph(route: Any): Boolean =
    this?.hierarchy?.any { it.hasRoute(route::class) } == true

private fun navigateTopLevel(navController: NavHostController, route: Any) {
    if (route is HomeGraph && navController.currentDestination.isLeafRoute(Study)) {
        navController.popBackStack(Home, inclusive = false)
        return
    }
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
