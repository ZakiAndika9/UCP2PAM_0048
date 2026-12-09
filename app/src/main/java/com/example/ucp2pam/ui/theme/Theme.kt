package com.example.ucp2pam.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.example.ucp2pam.R

private val DarkColorScheme
    @Composable get() = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = colorResource(R.color.brand_background_dark),
    surface = colorResource(R.color.brand_surface_dark),
    surfaceVariant = colorResource(R.color.brand_container_dark),
    primaryContainer = colorResource(R.color.brand_container_dark),
    onPrimaryContainer = colorResource(R.color.brand_on_surface_dark),
    onBackground = colorResource(R.color.brand_on_surface_dark),
    onSurface = colorResource(R.color.brand_on_surface_dark),
    onSurfaceVariant = colorResource(R.color.brand_muted_dark),
    outline = colorResource(R.color.brand_outline_dark)
)

private val LightColorScheme
    @Composable get() = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = colorResource(R.color.brand_background),
    surface = colorResource(R.color.brand_surface),
    surfaceVariant = colorResource(R.color.brand_container),
    primaryContainer = colorResource(R.color.brand_container),
    onPrimaryContainer = colorResource(R.color.brand_on_container),
    onBackground = colorResource(R.color.brand_on_surface),
    onSurface = colorResource(R.color.brand_on_surface),
    onSurfaceVariant = colorResource(R.color.brand_muted),
    outline = colorResource(R.color.brand_outline)

)

@Composable
fun Ucp2pamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = resourceShapes(),
        content = content
    )
}