package com.zs.kmptest

import androidx.compose.runtime.*
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.feature.onboarding.OnboardingScreen
import com.zs.kmptest.repository.UserRepository

@Composable
fun App() {
    val db = remember { AppDatabase() }
    var showOnboarding by remember { mutableStateOf<Boolean?>(null) }
    var userId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val userRepo = UserRepository(db)
        userRepo.getFirstUserProfile().collect { profile ->
            if (profile == null) {
                showOnboarding = true
            } else {
                userId = profile.id
                showOnboarding = false
            }
        }
    }

    when (showOnboarding) {
        null -> {
            // Loading
        }
        true -> {
            OnboardingScreen(
                db = db,
                onComplete = {
                    showOnboarding = false
                    // userId will be picked up from the next LaunchedEffect cycle
                }
            )
        }
        false -> {
            // After onboarding completes, reload the user ID
            LaunchedEffect(Unit) {
                if (userId == null) {
                    val userRepo = UserRepository(db)
                    userRepo.getFirstUserProfile().collect { profile ->
                        if (profile != null) {
                            userId = profile.id
                        }
                    }
                }
            }
            MainScreen(db = db, userId = userId)
        }
    }
}
