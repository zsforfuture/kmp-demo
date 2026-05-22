package com.zs.kmptest

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.feature.growth.GrowthScreen
import com.zs.kmptest.feature.home.HomeScreen
import com.zs.kmptest.feature.settings.SettingsScreen
import com.zs.kmptest.feature.summary.SummaryScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kmptest.shared.generated.resources.Res
import kmptest.shared.generated.resources.ic_home
import kmptest.shared.generated.resources.ic_discover
import kmptest.shared.generated.resources.ic_settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    db: AppDatabase,
    userId: String? = null,
    onAiConfigClick: () -> Unit = {}
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    val currentUserId = userId ?: "default_user"

    if (showSettings) {
        SettingsScreen(
            onBack = { showSettings = false },
            userId = currentUserId,
            db = db
        )
        return
    }

    val tabs = listOf(
        TabItem(Res.drawable.ic_home, "首页"),
        TabItem(Res.drawable.ic_discover, "成长"),
        TabItem(Res.drawable.ic_settings, "总结")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Noma") },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Text("🤖")
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = tab.contentDesc
                            )
                        },
                        label = { Text(tab.contentDesc) },
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (selectedIndex) {
                0 -> HomeScreen(db = db, userId = userId)
                1 -> GrowthScreen(db = db, userId = currentUserId)
                2 -> SummaryScreen(db = db, userId = currentUserId)
            }
        }
    }
}

private data class TabItem(
    val iconRes: DrawableResource,
    val contentDesc: String
)
