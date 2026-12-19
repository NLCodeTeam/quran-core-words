package app.qurancorewords

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import app.qurancorewords.ui.catalog.CatalogScreen
import app.qurancorewords.ui.catalog.WordDetailScreen
import app.qurancorewords.ui.catalog.WordReferencesScreen
import app.qurancorewords.ui.home.HomeScreen
import app.qurancorewords.ui.names.NamesScreen
import app.qurancorewords.ui.progress.CardProgressScreen
import app.qurancorewords.ui.quiz.QuizScreen
import app.qurancorewords.ui.settings.AboutScreen
import app.qurancorewords.ui.settings.SettingsScreen
import app.qurancorewords.ui.statistics.StatisticsScreen
import app.qurancorewords.ui.study.StudyScreen

@Composable
fun AppNavigation(navController: NavHostController, container: AppContainer) {
    NavHost(navController = navController, startDestination = HomeGraph) {
        navigation<HomeGraph>(startDestination = Home) {
            composable<Home> {
                HomeScreen(
                    container = container,
                    onStartStudy = { navController.navigate(Study) },
                    onStartQuiz = { navController.navigate(QuizGraph) },
                    onOpenStatistics = { navController.navigate(Statistics) },
                    onOpenCardProgress = { navController.navigate(CardProgress) },
                )
            }
            composable<Study> {
                StudyScreen(
                    container = container,
                    onBackHome = { navController.popBackStack(Home, inclusive = false) },
                )
            }
            composable<Statistics> {
                StatisticsScreen(container = container)
            }
            composable<CardProgress> {
                CardProgressScreen(container = container)
            }
        }
        navigation<CatalogGraph>(startDestination = Catalog) {
            composable<Catalog> {
                CatalogScreen(
                    container = container,
                    onOpenWord = { navController.navigate(WordDetail(it)) },
                )
            }
            composable<WordDetail> { backStackEntry ->
                WordDetailScreen(
                    container = container,
                    wordId = backStackEntry.toRoute<WordDetail>().wordId,
                    onOpenReferences = { navController.navigate(WordReferences(it)) },
                    onOpenWord = { nextId ->
                        navController.navigate(WordDetail(nextId)) {
                            popUpTo(backStackEntry.destination.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable<WordReferences> { backStackEntry ->
                WordReferencesScreen(
                    container = container,
                    wordId = backStackEntry.toRoute<WordReferences>().wordId,
                )
            }
        }
        navigation<NamesGraph>(startDestination = Names) {
            composable<Names> {
                NamesScreen(container = container)
            }
        }
        navigation<QuizGraph>(startDestination = Quiz) {
            composable<Quiz> {
                QuizScreen(container = container)
            }
        }
        navigation<SettingsGraph>(startDestination = Settings) {
            composable<Settings> {
                SettingsScreen(
                    container = container,
                    onOpenAbout = { navController.navigate(About) },
                )
            }
            composable<About> {
                AboutScreen(container = container)
            }
        }
    }
}
