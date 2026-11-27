package com.rdapps.aboutme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.rdapps.aboutme.di.appModule
import com.rdapps.aboutme.theme.PortfolioTheme
import com.rdapps.aboutme.viewmodel.AppViewModel
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration

@Composable
@Preview
fun App() {
    KoinApplication(configuration = koinConfiguration { modules(appModule) }) {
        val viewModel: AppViewModel = koinViewModel()
        val isSystemInDarkTheme = isSystemInDarkTheme()
        var isDarkTheme by remember { mutableStateOf(isSystemInDarkTheme) }

        PortfolioTheme(isDarkTheme) {
            PortfolioScreen(
                isDark = isDarkTheme,
                onToggleTheme = {
                    isDarkTheme = !isDarkTheme
                    viewModel.trackEvent(AppViewModel.Events.ToggleTheme)
                },
                onEvent = {
                    when (it) {
                        is PortfolioScreenEvent.TrackEvent -> viewModel.trackEvent(it.event)
                    }
                }
            )
        }
    }
}
