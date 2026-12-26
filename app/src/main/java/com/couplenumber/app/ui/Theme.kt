package com.couplenumber.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFD6336C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDEE9),
    onPrimaryContainer = Color(0xFF3F0020),
    secondary = Color(0xFF6741D9),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E0FF),
    onSecondaryContainer = Color(0xFF1E0A5C),
    background = Color(0xFFFFF7FA),
    onBackground = Color(0xFF28161C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF28161C),
    surfaceVariant = Color(0xFFF7E6EC),
    onSurfaceVariant = Color(0xFF52434A),
    outline = Color(0xFF85727A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB0CA),
    onPrimary = Color(0xFF650033),
    primaryContainer = Color(0xFF8C1650),
    onPrimaryContainer = Color(0xFFFFD9E4),
    secondary = Color(0xFFCDBDFF),
    onSecondary = Color(0xFF34148F),
    secondaryContainer = Color(0xFF4B2BA6),
    onSecondaryContainer = Color(0xFFE9DDFF),
    background = Color(0xFF1B1115),
    onBackground = Color(0xFFF2DDE3),
    surface = Color(0xFF241A1E),
    onSurface = Color(0xFFF2DDE3),
    surfaceVariant = Color(0xFF3B2D33),
    onSurfaceVariant = Color(0xFFD7C1C8),
    outline = Color(0xFF9F8C93),
)

/**
 * Burmese text looks best in a real Myanmar Unicode font. If you add
 * app/src/main/res/font/noto_sans_myanmar.ttf it is used automatically (also fixes
 * phones that show Burmese incorrectly); without it the phone's own font is used.
 */
@Composable
fun CoupleNumberTheme(lang: Lang = Lang.EN, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val burmeseFont = remember {
        val id = context.resources.getIdentifier("noto_sans_myanmar", "font", context.packageName)
        if (id != 0) FontFamily(Font(id)) else null
    }
    val typography = remember(lang, burmeseFont) {
        if (lang == Lang.MY) Typography().forBurmese(burmeseFont) else Typography()
    }
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = typography,
        content = content,
    )
}

/** Burmese letters are tall, so give every text style more line height. */
private fun Typography.forBurmese(font: FontFamily?): Typography {
    fun TextStyle.my() = copy(fontFamily = font ?: fontFamily, lineHeight = fontSize * 1.7f)
    return copy(
        displayLarge = displayLarge.my(), displayMedium = displayMedium.my(), displaySmall = displaySmall.my(),
        headlineLarge = headlineLarge.my(), headlineMedium = headlineMedium.my(), headlineSmall = headlineSmall.my(),
        titleLarge = titleLarge.my(), titleMedium = titleMedium.my(), titleSmall = titleSmall.my(),
        bodyLarge = bodyLarge.my(), bodyMedium = bodyMedium.my(), bodySmall = bodySmall.my(),
        labelLarge = labelLarge.my(), labelMedium = labelMedium.my(), labelSmall = labelSmall.my(),
    )
}
