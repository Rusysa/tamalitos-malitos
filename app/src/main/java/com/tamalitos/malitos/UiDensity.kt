package com.tamalitos.malitos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal enum class DensityMode(val label: String, val contentScale: Float = 1f) {
    AUTO("Automática"),
    COMPACT("Compacta"),
    EXTRA_COMPACT("Muy compacta", 0.82f),
    COMFORTABLE("Cómoda");

    fun isCompact(widthDp: Int, heightDp: Int): Boolean = when (this) {
        AUTO -> (widthDp in 1..599 || heightDp in 1..479)
        COMPACT, EXTRA_COMPACT -> true
        COMFORTABLE -> false
    }
}

internal data class LayoutDensity(val compact: Boolean, val extraCompact: Boolean = false) {
    val pagePadding: Dp get() = if (compact) 12.dp else 20.dp
    val cardPadding: Dp get() = if (compact) 12.dp else 20.dp
    val sectionGap: Dp get() = if (compact) 8.dp else 12.dp
}

internal val LocalLayoutDensity = staticCompositionLocalOf { LayoutDensity(compact = false) }

/** Apply only to the content: navigation breakpoints and confirmation dialogs use device density. */
@Composable
internal fun ScaledContent(mode: DensityMode, content: @Composable () -> Unit) {
    val device = LocalDensity.current
    val density = if (mode.contentScale == 1f) device else Density(device.density * mode.contentScale, device.fontScale)
    CompositionLocalProvider(LocalDensity provides density, content = content)
}
