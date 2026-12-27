package cloud.mike.divelog.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cloud.mike.divelog.R

@Composable
fun DiveTheme(content: @Composable () -> Unit) {
    val colorScheme = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        staticColorScheme()
    } else {
        // Use colors based on user's wallpaper ("Material You")
        dynamicColorScheme()
    }
    MaterialTheme(colorScheme = colorScheme) {
        // Default content color for anything outside a Surface (e.g. previews)
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground, content = content)
    }
}

/** Same colors as the XML theme (themes.xml), which is still used for the splash screen and system windows. */
@Composable
@ReadOnlyComposable
private fun staticColorScheme(): ColorScheme = if (isSystemInDarkTheme()) {
    darkColorScheme(
        primary = colorResource(R.color.md_theme_dark_primary),
        onPrimary = colorResource(R.color.md_theme_dark_onPrimary),
        primaryContainer = colorResource(R.color.md_theme_dark_primaryContainer),
        onPrimaryContainer = colorResource(R.color.md_theme_dark_onPrimaryContainer),
        secondary = colorResource(R.color.md_theme_dark_secondary),
        onSecondary = colorResource(R.color.md_theme_dark_onSecondary),
        secondaryContainer = colorResource(R.color.md_theme_dark_secondaryContainer),
        onSecondaryContainer = colorResource(R.color.md_theme_dark_onSecondaryContainer),
        tertiary = colorResource(R.color.md_theme_dark_tertiary),
        onTertiary = colorResource(R.color.md_theme_dark_onTertiary),
        tertiaryContainer = colorResource(R.color.md_theme_dark_tertiaryContainer),
        onTertiaryContainer = colorResource(R.color.md_theme_dark_onTertiaryContainer),
        error = colorResource(R.color.md_theme_dark_error),
        onError = colorResource(R.color.md_theme_dark_onError),
        errorContainer = colorResource(R.color.md_theme_dark_errorContainer),
        onErrorContainer = colorResource(R.color.md_theme_dark_onErrorContainer),
        background = colorResource(R.color.md_theme_dark_background),
        onBackground = colorResource(R.color.md_theme_dark_onBackground),
        surface = colorResource(R.color.md_theme_dark_surface),
        onSurface = colorResource(R.color.md_theme_dark_onSurface),
        surfaceVariant = colorResource(R.color.md_theme_dark_surfaceVariant),
        onSurfaceVariant = colorResource(R.color.md_theme_dark_onSurfaceVariant),
        outline = colorResource(R.color.md_theme_dark_outline),
        inverseOnSurface = colorResource(R.color.md_theme_dark_inverseOnSurface),
        inverseSurface = colorResource(R.color.md_theme_dark_inverseSurface),
        inversePrimary = colorResource(R.color.md_theme_dark_inversePrimary),
    )
} else {
    lightColorScheme(
        primary = colorResource(R.color.md_theme_light_primary),
        onPrimary = colorResource(R.color.md_theme_light_onPrimary),
        primaryContainer = colorResource(R.color.md_theme_light_primaryContainer),
        onPrimaryContainer = colorResource(R.color.md_theme_light_onPrimaryContainer),
        secondary = colorResource(R.color.md_theme_light_secondary),
        onSecondary = colorResource(R.color.md_theme_light_onSecondary),
        secondaryContainer = colorResource(R.color.md_theme_light_secondaryContainer),
        onSecondaryContainer = colorResource(R.color.md_theme_light_onSecondaryContainer),
        tertiary = colorResource(R.color.md_theme_light_tertiary),
        onTertiary = colorResource(R.color.md_theme_light_onTertiary),
        tertiaryContainer = colorResource(R.color.md_theme_light_tertiaryContainer),
        onTertiaryContainer = colorResource(R.color.md_theme_light_onTertiaryContainer),
        error = colorResource(R.color.md_theme_light_error),
        onError = colorResource(R.color.md_theme_light_onError),
        errorContainer = colorResource(R.color.md_theme_light_errorContainer),
        onErrorContainer = colorResource(R.color.md_theme_light_onErrorContainer),
        background = colorResource(R.color.md_theme_light_background),
        onBackground = colorResource(R.color.md_theme_light_onBackground),
        surface = colorResource(R.color.md_theme_light_surface),
        onSurface = colorResource(R.color.md_theme_light_onSurface),
        surfaceVariant = colorResource(R.color.md_theme_light_surfaceVariant),
        onSurfaceVariant = colorResource(R.color.md_theme_light_onSurfaceVariant),
        outline = colorResource(R.color.md_theme_light_outline),
        inverseOnSurface = colorResource(R.color.md_theme_light_inverseOnSurface),
        inverseSurface = colorResource(R.color.md_theme_light_inverseSurface),
        inversePrimary = colorResource(R.color.md_theme_light_inversePrimary),
    )
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
@ReadOnlyComposable
private fun dynamicColorScheme(): ColorScheme {
    val context = LocalContext.current
    return if (isSystemInDarkTheme()) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Immutable
data class Spacing(
    val cardPadding: Dp,
    val screenPadding: Dp,
    val sheetPadding: Dp,
    val dialogPadding: Dp,
)

@Suppress("UnusedReceiverParameter")
val MaterialTheme.spacing
    get() = Spacing(
        cardPadding = 16.dp,
        screenPadding = 16.dp,
        sheetPadding = 16.dp,
        dialogPadding = 24.dp,
    )
