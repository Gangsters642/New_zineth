package com.zenith.assistant.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenith.assistant.di.AppContainer
import com.zenith.assistant.ui.chat.ChatScreen
import com.zenith.assistant.ui.chat.ChatViewModel
import com.zenith.assistant.ui.home.HomeScreen
import com.zenith.assistant.ui.home.HomeViewModel
import com.zenith.assistant.ui.settings.SettingsScreen
import com.zenith.assistant.ui.settings.SettingsViewModel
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
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(ZenithRoutes.HOME, "Home", Icons.Filled.Home),
    BottomNavItem(ZenithRoutes.CHAT, "Chat", Icons.Filled.Send),
    BottomNavItem(ZenithRoutes.VOICE, "Voice", Icons.Filled.Mic),
    BottomNavItem(ZenithRoutes.SETTINGS, "Settings", Icons.Filled.Settings)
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

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = { navigateTo(item.route) },
                        icon = {
                            Icon(imageVector = item.icon, contentDescription = item.label)
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ZenithRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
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
}
