package com.zs.kmptest

import androidx.compose.runtime.*
import com.zs.kmptest.core.design.NomaTheme
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.feature.onboarding.OnboardingScreen
import com.zs.kmptest.model.theme.ThemeMode
import com.zs.kmptest.model.theme.ThemeStyle
import com.zs.kmptest.repository.ThemeRepository
import com.zs.kmptest.repository.UserRepository

@Composable
fun App() {
    val db = remember { AppDatabase() }
    var showOnboarding by remember { mutableStateOf<Boolean?>(null) }
    var userId by remember { mutableStateOf<String?>(null) }
    var themeStyle by remember { mutableStateOf(ThemeStyle.WARM_ORGANIC) }
    var themeMode by remember { mutableStateOf(ThemeMode.CALM_FOCUS) }

    // Check for existing user on first composition
    LaunchedEffect(Unit) {
        val userRepo = UserRepository(db)

        // Check if a user already exists
        val profile = userRepo.getFirstUserProfile()
        profile.collect { p ->
            if (p == null) {
                showOnboarding = true
            } else {
                userId = p.id
                showOnboarding = false
            }
        }
    }

    // Load theme state when userId becomes available
    LaunchedEffect(userId) {
        val uid = userId
        if (uid != null) {
            val themeRepo = ThemeRepository(db)
            themeRepo.getThemeState(uid).collect { state ->
                if (state != null) {
                    themeStyle = state.activeStyle
                    themeMode = state.activeThemeMode
                }
            }
        }
    }

    NomaTheme(style = themeStyle, mode = themeMode) {
        when (showOnboarding) {
            null -> {
                // Loading state — nothing to show yet
            }
            true -> {
                OnboardingScreen(
                    db = db,
                    onComplete = { newUserId ->
                        userId = newUserId
                        showOnboarding = false
                    }
                )
            }
            false -> {
                MainScreen(db = db, userId = userId)
            }
        }
    }
}
