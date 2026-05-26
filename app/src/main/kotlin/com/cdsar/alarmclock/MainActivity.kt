package com.cdsar.alarmclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cdsar.alarmclock.data.ThemeRepository
import com.cdsar.alarmclock.ui.AppNavHost
import com.cdsar.alarmclock.ui.theme.AlarmClockTheme
import com.cdsar.alarmclock.ui.theme.AppTheme
import com.cdsar.alarmclock.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var themeRepository: ThemeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appTheme by themeRepository.currentTheme
                .collectAsStateWithLifecycle(initialValue = AppTheme.MidnightBlue)
            val themeMode by themeRepository.currentThemeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT  -> false
                ThemeMode.DARK   -> true
                ThemeMode.SYSTEM -> systemDark
            }
            val colorScheme = if (darkTheme) appTheme.darkScheme else appTheme.lightScheme

            AlarmClockTheme(colorScheme = colorScheme) {
                AppNavHost()
            }
        }
    }
}
