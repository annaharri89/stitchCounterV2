package dev.harrisonsoftware.stitchCounter.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val ELEVATED_CARD_ELEVATION = 2.dp

private val SURFACE_CONTAINER_LOW_ELEVATION = 1.dp
private val SURFACE_CONTAINER_ELEVATION = 3.dp
private val SURFACE_CONTAINER_HIGH_ELEVATION = 6.dp

private val LightSurface = Color(0xFFFFFBFE)
private val LightOnSurface = Color(0xFF1C1B1F)
private val LightSurfaceVariant = Color(0xFFE7E0EC)
private val LightOnSurfaceVariant = Color(0xFF49454F)
private val LightOutline = Color(0xFF79747E)
private val LightOutlineVariant = Color(0xFFCAC4D0)
private val LightInverseSurface = Color(0xFF313033)
private val LightInverseOnSurface = Color(0xFFF4EFF4)

private val DarkSurface = Color(0xFF1C1B1F)
private val DarkOnSurface = Color(0xFFE6E1E5)
private val DarkSurfaceVariant = Color(0xFF49454F)
private val DarkOnSurfaceVariant = Color(0xFFCAC4D0)
private val DarkOutline = Color(0xFF938F99)
private val DarkOutlineVariant = Color(0xFF49454F)
private val DarkInverseSurface = Color(0xFFE6E1E5)
private val DarkInverseOnSurface = Color(0xFF313033)

/**
 * Material 3 1.3 changed the default surface colors and stopped tinting components with
 * tonal elevation. These themes never set the surface roles, so this pins the 1.2 look:
 * the old baseline colors, and container roles equal to the old tonal elevation tints.
 */
internal fun ColorScheme.withMaterial12Surfaces(isDark: Boolean): ColorScheme {
    val pinned = if (isDark) {
        copy(
            background = DarkSurface,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            outlineVariant = DarkOutlineVariant,
            inverseSurface = DarkInverseSurface,
            inverseOnSurface = DarkInverseOnSurface
        )
    } else {
        copy(
            background = LightSurface,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            outlineVariant = LightOutlineVariant,
            inverseSurface = LightInverseSurface,
            inverseOnSurface = LightInverseOnSurface
        )
    }
    return pinned.copy(
        surfaceContainerLowest = pinned.surface,
        surfaceContainerLow = pinned.surfaceColorAtElevation(SURFACE_CONTAINER_LOW_ELEVATION),
        surfaceContainer = pinned.surfaceColorAtElevation(SURFACE_CONTAINER_ELEVATION),
        surfaceContainerHigh = pinned.surfaceColorAtElevation(SURFACE_CONTAINER_HIGH_ELEVATION),
        surfaceContainerHighest = pinned.surfaceVariant
    )
}

@Composable
fun elevatedCardContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceColorAtElevation(ELEVATED_CARD_ELEVATION)
