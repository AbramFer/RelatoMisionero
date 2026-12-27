package misionero.y.rumbo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import misionero.y.rumbo.ui.MissionViewModel
import misionero.y.rumbo.ui.screens.HomeScreen
import misionero.y.rumbo.ui.screens.StoryReaderScreen
import misionero.y.rumbo.ui.theme.RelatoMisioneroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RelatoMisioneroTheme {
                RelatoMisioneroApp()
            }
        }
    }
}

@Composable
fun RelatoMisioneroApp(viewModel: MissionViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val stories = uiState.quarter?.storiesFor(userPrefs.selectedEdition).orEmpty()
            val featured = viewModel.getFeaturedStory(stories)
            HomeScreen(
                uiState = uiState,
                userPrefs = userPrefs,
                featuredStory = featured,
                onSelectEdition = viewModel::selectEdition,
                onStoryClick = { storyId ->
                    navController.navigate("story/$storyId")
                },
                onSyncClick = viewModel::syncRemote,
                onDismissSyncMessage = viewModel::clearSyncMessage
            )
        }

        composable(
            route = "story/{storyId}",
            arguments = listOf(navArgument("storyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val storyId = backStackEntry.arguments?.getString("storyId").orEmpty()
            val match = viewModel.findStoryById(storyId)
            if (match != null) {
                val (story, siblingList) = match
                val currentIdx = siblingList.indexOfFirst { it.id == story.id }
                val prev = siblingList.getOrNull(currentIdx - 1)
                val next = siblingList.getOrNull(currentIdx + 1)

                StoryReaderScreen(
                    story = story,
                    previousStory = prev,
                    nextStory = next,
                    userPrefs = userPrefs,
                    onBack = { navController.popBackStack() },
                    onNavigateToStory = { targetId ->
                        navController.navigate("story/$targetId") {
                            popUpTo("home")
                        }
                    },
                    onToggleRead = { viewModel.toggleStoryRead(story.id) },
                    onIncreaseFont = viewModel::increaseFontSize,
                    onDecreaseFont = viewModel::decreaseFontSize,
                    onSelectTheme = viewModel::setReaderTheme,
                    onToggleKeepScreenOn = viewModel::setKeepScreenOn
                )
            }
        }
    }
}
