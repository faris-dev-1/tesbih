package com.tasbihpro.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.tasbihpro.app.data.model.*

@Composable fun TasbihTheme(p: UserPreferences, content: @Composable () -> Unit) {
    val black = p.night == Night.AMOLED || p.palette == ThemePreset.Minimal
    val dark = black || p.night == Night.Dark || (p.night == Night.System && isSystemInDarkTheme())
    val darkAccent = if (black) NightAccent else lerp(Color(p.palette.accent), Color.White, .64f)
    val scheme = if (dark) darkColorScheme(primary = darkAccent, secondary = Color(0xFFE7C48B),
        background = if (black) Color.Black else Color(0xFF101B19), surface = if (black) Color.Black else Color(0xFF162320),
        surfaceVariant = Color(0xFF253430), onSurface = Color(0xFFE3E8DF), onSurfaceVariant = Color(0xFFBDC9C1))
    else lightColorScheme(primary = Color(p.palette.accent), onPrimary = Color.White, secondary = Color(0xFF795F2D),
        background = Color(p.palette.paper), surface = Color(p.palette.paper), surfaceVariant = Color(0xFFE7EBE2),
        primaryContainer = Color(0xFFDCEBE1), onPrimaryContainer = Color(0xFF163F34),
        onSurface = Color(0xFF192E28), onSurfaceVariant = Color(0xFF52645A))
    MaterialTheme(colorScheme = scheme, content = content)
}
