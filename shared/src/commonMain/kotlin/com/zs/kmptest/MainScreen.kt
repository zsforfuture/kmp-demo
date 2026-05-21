package com.zs.kmptest

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.zs.kmptest.ui.discover.DiscoverScreen
import com.zs.kmptest.ui.home.HomeScreen
import com.zs.kmptest.ui.settings.SettingsScreen
import kmptest.shared.generated.resources.Res
import kmptest.shared.generated.resources.ic_discover
import kmptest.shared.generated.resources.ic_home
import kmptest.shared.generated.resources.ic_settings
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun MainScreen() {
    var selectedIndex by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        TabItem(Res.drawable.ic_home, "首页"),
        TabItem(Res.drawable.ic_discover, "发现"),
        TabItem(Res.drawable.ic_settings, "设置")
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.safeDrawing
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = tab.contentDesc
                            )
                        },
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedIndex) {
            0 -> HomeScreen(modifier = Modifier.padding(innerPadding).fillMaxSize())
            1 -> DiscoverScreen(modifier = Modifier.padding(innerPadding).fillMaxSize())
            2 -> SettingsScreen(modifier = Modifier.padding(innerPadding).fillMaxSize())
        }
    }
}

private data class TabItem(
    val iconRes: DrawableResource,
    val contentDesc: String
)
