package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GoogleAuthManagementDialog
import com.example.ui.components.MonochromeBottomBar
import com.example.ui.components.MonochromeTopBar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.ApexEsportsTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.EsportsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val esportsViewModel: EsportsViewModel = viewModel()
            val isDarkMode by esportsViewModel.isDarkMode.collectAsState()

            ApexEsportsTheme(darkTheme = isDarkMode) {
                MainAppScreen(viewModel = esportsViewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: EsportsViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val selectedTournament by viewModel.selectedTournament.collectAsState()
    val activeChatFriend by viewModel.activeChatFriend.collectAsState()
    val activeStreamToWatch by viewModel.activeStreamToWatch.collectAsState()
    val activeClipToWatch by viewModel.activeClipToWatch.collectAsState()
    val showGoogleAuth by viewModel.showGoogleAuthModal.collectAsState()
    val profile by viewModel.profile.collectAsState()

    // Back Handling for Sub-views and Tabs
    BackHandler(
        enabled = selectedTournament != null ||
                activeChatFriend != null ||
                activeStreamToWatch != null ||
                activeClipToWatch != null ||
                currentTab != AppTab.HOME
    ) {
        when {
            activeClipToWatch != null -> viewModel.closeClip()
            activeStreamToWatch != null -> viewModel.closeStream()
            activeChatFriend != null -> viewModel.closeChat()
            selectedTournament != null -> viewModel.closeTournamentDetails()
            currentTab != AppTab.HOME -> viewModel.selectTab(AppTab.HOME)
        }
    }

    val subtitle = when (currentTab) {
        AppTab.HOME -> "Feed & Updates"
        AppTab.LIVE -> "Live Stream Aggregator"
        AppTab.TOURNAMENTS -> "Tournament Hub"
        AppTab.CHAT -> "Direct Messaging"
        AppTab.PROFILE -> "Esports Portfolio"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            MonochromeTopBar(
                title = "APEX ESPORTS",
                subtitle = subtitle,
                isDarkMode = isDarkMode,
                onToggleTheme = { viewModel.toggleMonochromeTheme() },
                onOpenGoogleAuth = { viewModel.setGoogleAuthModalVisible(true) }
            )
        },
        bottomBar = {
            MonochromeBottomBar(
                currentTab = currentTab,
                onSelectTab = { viewModel.selectTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentTab,
                label = "tab_crossfade"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(viewModel = viewModel)
                    AppTab.LIVE -> LiveScreen(viewModel = viewModel)
                    AppTab.TOURNAMENTS -> TournamentsScreen(viewModel = viewModel)
                    AppTab.CHAT -> ChatScreen(viewModel = viewModel)
                    AppTab.PROFILE -> ProfileScreen(viewModel = viewModel)
                }
            }
        }
    }

    // Global Google Authentication & Security Details Dialog
    if (showGoogleAuth) {
        GoogleAuthManagementDialog(
            gmail = profile.gmail,
            onDismiss = { viewModel.setGoogleAuthModalVisible(false) }
        )
    }
}
