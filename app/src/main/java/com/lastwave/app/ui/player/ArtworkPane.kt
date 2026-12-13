package com.lastwave.app.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Plain artwork slot. Kept separate from the artwork itself so the player can
 * swap the sleeve for shuffle/radio artwork without changing its sizing.
 */
@Composable
internal fun ArtworkPane(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier) { content() }
}
