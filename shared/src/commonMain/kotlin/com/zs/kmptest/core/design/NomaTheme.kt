package com.zs.kmptest.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.zs.kmptest.model.theme.ThemeMode
import com.zs.kmptest.model.theme.ThemeStyle

@Composable
fun NomaTheme(
    style: ThemeStyle = ThemeStyle.WARM_ORGANIC,
    mode: ThemeMode = ThemeMode.CALM_FOCUS,
    content: @Composable () -> Unit
) {
    val colorScheme = when (style) {
        ThemeStyle.WARM_ORGANIC -> lightColorScheme(
            primary = NomaColors.WarmPrimary,
            onPrimary = NomaColors.WarmOnPrimary,
            primaryContainer = NomaColors.WarmPrimaryContainer,
            onPrimaryContainer = NomaColors.WarmOnPrimaryContainer,
            secondary = NomaColors.WarmSecondary,
            background = NomaColors.WarmBackground,
            onBackground = NomaColors.WarmOnBackground,
            surface = NomaColors.WarmSurface,
            onSurface = NomaColors.WarmOnSurface,
            error = NomaColors.WarmError
        )
        ThemeStyle.DARK_CYBER -> darkColorScheme(
            primary = NomaColors.CyberPrimary,
            onPrimary = NomaColors.CyberOnPrimary,
            primaryContainer = NomaColors.CyberPrimaryContainer,
            onPrimaryContainer = NomaColors.CyberOnPrimaryContainer,
            secondary = NomaColors.CyberSecondary,
            background = NomaColors.CyberBackground,
            onBackground = NomaColors.CyberOnBackground,
            surface = NomaColors.CyberSurface,
            onSurface = NomaColors.CyberOnSurface,
            error = NomaColors.CyberError
        )
        ThemeStyle.SOFT_PLAYFUL -> lightColorScheme(
            primary = NomaColors.SoftPrimary,
            onPrimary = NomaColors.SoftOnPrimary,
            primaryContainer = NomaColors.SoftPrimaryContainer,
            onPrimaryContainer = NomaColors.SoftOnPrimaryContainer,
            secondary = NomaColors.SoftSecondary,
            background = NomaColors.SoftBackground,
            onBackground = NomaColors.SoftOnBackground,
            surface = NomaColors.SoftSurface,
            onSurface = NomaColors.SoftOnSurface,
            error = NomaColors.SoftError
        )
        ThemeStyle.MINIMAL_CLEAN -> lightColorScheme(
            primary = NomaColors.MinimalPrimary,
            onPrimary = NomaColors.MinimalOnPrimary,
            primaryContainer = NomaColors.MinimalPrimaryContainer,
            onPrimaryContainer = NomaColors.MinimalOnPrimaryContainer,
            secondary = NomaColors.MinimalSecondary,
            background = NomaColors.MinimalBackground,
            onBackground = NomaColors.MinimalOnBackground,
            surface = NomaColors.MinimalSurface,
            onSurface = NomaColors.MinimalOnSurface,
            error = NomaColors.MinimalError
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
