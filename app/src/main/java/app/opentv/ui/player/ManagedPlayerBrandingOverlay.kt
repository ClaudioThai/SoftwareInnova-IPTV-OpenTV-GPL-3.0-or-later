/*
 * This file is part of OpenTV.
 * Copyright (C) 2027 The OpenTV Contributors
 * Licensed under the GNU General Public License v3.0 or later.
 */
package app.opentv.ui.player

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * Validated, effective branding supplied by the device-branding repository.
 *
 * URL validation, tenant scoping and persistence belong to the repository/API layer. This
 * presentation model deliberately contains no credentials and must never be populated from an
 * untrusted provider playlist.
 */
data class ManagedPlayerBranding(
    val enabled: Boolean,
    val logoUrl: String?,
    val opacity: Float = 0.55f,
    val widthDp: Int = 88,
    val marginDp: Int = 20,
    val showInLiveTv: Boolean = true,
    val showInVod: Boolean = true,
    val showInPip: Boolean = false,
) {
    /**
     * Clamp presentation values even if a malformed cached configuration reaches the UI.
     * The network/repository layer must still reject invalid configuration rather than relying
     * on this defensive presentation clamp.
     */
    val safeOpacity: Float get() = opacity.coerceIn(0.20f, 0.80f)
    val safeWidthDp: Int get() = widthDp.coerceIn(48, 144)
    val safeMarginDp: Int get() = marginDp.coerceIn(12, 40)
}

/**
 * Passive player watermark. It intentionally has no click, focus, pointer or key handlers, so
 * player gestures and DPAD navigation continue to reach the existing player root.
 *
 * The caller decides whether the current surface is Live TV/VOD/PiP and whether a channel is
 * locked. The caller must pass only an HTTPS URL already approved by the branding repository.
 */
@Composable
internal fun BoxScope.ManagedPlayerBrandingOverlay(
    branding: ManagedPlayerBranding?,
    isLiveTv: Boolean,
    isPip: Boolean,
    isLocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val config = branding ?: return
    val url = config.logoUrl?.takeIf { it.startsWith("https://", ignoreCase = true) } ?: return
    if (!config.enabled || isLocked || (isPip && !config.showInPip)) return
    if (isLiveTv && !config.showInLiveTv) return
    if (!isLiveTv && !config.showInVod) return

    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .align(androidx.compose.ui.Alignment.TopEnd)
            .padding(top = config.safeMarginDp.dp, end = config.safeMarginDp.dp)
            .size(width = config.safeWidthDp.dp, height = (config.safeWidthDp * 0.56f).dp)
            .alpha(config.safeOpacity),
    )
}
