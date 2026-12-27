package misionero.y.rumbo

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalContext
import misionero.y.rumbo.ads.AdManager
import misionero.y.rumbo.ads.AdaptiveBannerAd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import misionero.y.rumbo.ui.AppStrings
import misionero.y.rumbo.ui.MissionViewModel
import misionero.y.rumbo.ui.screens.HomeScreen
import misionero.y.rumbo.ui.screens.MissionInfoScreen
import misionero.y.rumbo.ui.screens.StoryReaderScreen
import misionero.y.rumbo.ui.screens.VideosScreen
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

private enum class MainTab(
    val route: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector
) {
    STORIES(
        route = "home",
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook
    ),
    VIDEOS(
        route = "videos",
        unselectedIcon = Icons.Outlined.PlayCircle,
        selectedIcon = Icons.Filled.PlayCircle
    ),
    MISSION(
        route = "mission",
        unselectedIcon = Icons.Outlined.Public,
        selectedIcon = Icons.Filled.Public
    );

    fun label(strings: AppStrings): String = when (this) {
        STORIES -> strings.tabStories
        VIDEOS -> strings.tabVideos
        MISSION -> strings.tabMission
    }
}

@Composable
fun RelatoMisioneroApp(viewModel: MissionViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val strings = remember(userPrefs.selectedLanguage) {
        AppStrings.forLanguage(userPrefs.selectedLanguage)
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = MainTab.entries.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }
    val activity = LocalContext.current as? Activity

    LaunchedEffect(showBottomBar) {
        AdManager.isReadingStory = !showBottomBar
    }

    LaunchedEffect(uiState.syncMessage) {
        val msg = uiState.syncMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSyncMessage()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    AdaptiveBannerAd()
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        tonalElevation = 0.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val tabLabel = tab.label(strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(MainTab.STORIES.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.STORIES.route
        ) {
            composable(MainTab.STORIES.route) {
                val stories = uiState.quarter?.storiesFor(userPrefs.selectedEdition).orEmpty()
                val featured = viewModel.getFeaturedStory(stories)
                HomeScreen(
                    uiState = uiState,
                    userPrefs = userPrefs,
                    strings = strings,
                    featuredStory = featured,
                    onSelectEdition = viewModel::selectEdition,
                    onSelectLanguage = viewModel::selectLanguage,
                    onStoryClick = { storyId ->
                        navController.navigate("story/$storyId")
                    },
                    onSyncClick = viewModel::syncRemote,
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(MainTab.VIDEOS.route) {
                VideosScreen(
                    quarter = uiState.quarter,
                    strings = strings,
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(MainTab.MISSION.route) {
                MissionInfoScreen(
                    quarter = uiState.quarter,
                    userPrefs = userPrefs,
                    strings = strings,
                    onSelectLanguage = viewModel::selectLanguage,
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(
                route = "story/{storyId}",
                arguments = listOf(navArgument("storyId") { type = NavType.StringType })
            ) { entry ->
                val storyId = entry.arguments?.getString("storyId").orEmpty()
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
                        strings = strings,
                        onBack = {
                            navController.popBackStack()
                            AdManager.onStoryClosed(activity)
                        },
                        onNavigateToStory = { targetId ->
                            navController.navigate("story/$targetId") {
                                popUpTo(MainTab.STORIES.route)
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
}
