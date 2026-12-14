package com.zenith.assistant.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenith.assistant.di.AppContainer
import com.zenith.assistant.ui.chat.ChatScreen
import com.zenith.assistant.ui.chat.ChatViewModel
import com.zenith.assistant.ui.components.BootSplash
import com.zenith.assistant.ui.components.CyberBackground
import com.zenith.assistant.ui.home.HomeScreen
import com.zenith.assistant.ui.home.HomeViewModel
import com.zenith.assistant.ui.settings.SettingsScreen
import com.zenith.assistant.ui.settings.SettingsViewModel
import com.zenith.assistant.ui.theme.ZenithHackerGreen
import com.zenith.assistant.ui.theme.ZenithMagenta
import com.zenith.assistant.ui.theme.ZenithNeonCyan
import com.zenith.assistant.ui.theme.ZenithPurple
import com.zenith.assistant.ui.voice.VoiceScreen
import com.zenith.assistant.ui.voice.VoiceViewModel

object ZenithRoutes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val VOICE = "voice"
    const val SETTINGS = "settings"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

private val bottomNavItems = listOf(
    BottomNavItem(ZenithRoutes.HOME, "HOME", Icons.Filled.Home, ZenithNeonCyan),
    BottomNavItem(ZenithRoutes.CHAT, "CHAT", Icons.Filled.Send, ZenithHackerGreen),
    BottomNavItem(ZenithRoutes.VOICE, "VOICE", Icons.Filled.Mic, ZenithMagenta),
    BottomNavItem(ZenithRoutes.SETTINGS, "CONFIG", Icons.Filled.Settings, ZenithPurple)
)

@Composable
fun ZenithNavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated hacker/VR world behind every screen.
        CyberBackground(modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xE6050818),
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = ZenithNeonCyan.copy(alpha = 0.22f)
                    )
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTo(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF00141A),
                                selectedTextColor = item.accent,
                                indicatorColor = item.accent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ZenithRoutes.HOME,
                modifier = Modifier
                    .padding(innerPadding)
                    .background(Color.Transparent),
                enterTransition = {
                    fadeIn() + slideInHorizontally(initialOffsetX = { it / 6 })
                },
                exitTransition = {
                    fadeOut() + slideOutHorizontally(targetOffsetX = { -it / 6 })
                },
                popEnterTransition = {
                    fadeIn() + slideInHorizontally(initialOffsetX = { -it / 6 })
                },
                popExitTransition = {
                    fadeOut() + slideOutHorizontally(targetOffsetX = { it / 6 })
                }
            ) {
                composable(ZenithRoutes.HOME) {
                    val viewModel: HomeViewModel = viewModel(
                        factory = container.homeViewModelFactory()
                    )
                    HomeScreen(
                        viewModel = viewModel,
                        onTalkToZenith = { navigateTo(ZenithRoutes.VOICE) },
                        onOpenChat = { navigateTo(ZenithRoutes.CHAT) },
                        onOpenVoice = { navigateTo(ZenithRoutes.VOICE) },
                        onOpenSettings = { navigateTo(ZenithRoutes.SETTINGS) }
                    )
                }

                composable(ZenithRoutes.CHAT) {
                    val viewModel: ChatViewModel = viewModel(
                        factory = container.chatViewModelFactory()
                    )
                    ChatScreen(viewModel = viewModel)
                }

                composable(ZenithRoutes.VOICE) {
                    val viewModel: VoiceViewModel = viewModel(
                        factory = container.voiceViewModelFactory()
                    )
                    VoiceScreen(
                        viewModel = viewModel,
                        onOpenChat = { navigateTo(ZenithRoutes.CHAT) }
                    )
                }

                composable(ZenithRoutes.SETTINGS) {
                    val viewModel: SettingsViewModel = viewModel(
                        factory = container.settingsViewModelFactory()
                    )
                    SettingsScreen(viewModel = viewModel)
                }
            }
        }

        // One-time boot sequence over everything.
        BootSplash()
    }
}
