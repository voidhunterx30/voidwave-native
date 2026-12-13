package com.lastwave.app.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lastwave.app.ui.theme.Backdrop
import com.lastwave.app.ui.theme.GlassQuality
import com.lastwave.app.ui.theme.LocalGlassQuality
import com.lastwave.app.ui.theme.isLiquidGlassBackdropSupported
import com.lastwave.app.ui.theme.liquidGlassSource
import com.lastwave.app.ui.theme.rememberLayerBackdrop
import com.lastwave.app.ui.theme.rememberStaticGlassBackdrop

/**
 * Puts [header] (an [ExpressiveHeader]) over [content] so content scrolls
 * under the glass. Stacked in a Column, the header only refracted its own
 * flat background and read as a solid bar.
 *
 * [header] gets the modifier and backdrop to pass to ExpressiveHeader.
 * [content] gets the header height to add to its scrollable's top content
 * padding; without glass it gets 0 and starts below the header as before.
 * Content is the backdrop source and the header a sibling, never inside it.
 *
 * On reduced glass the header keeps its pane, rim and sheen but samples a
 * static gradient, so the scrolling content is no longer re-recorded each frame.
 */
@Composable
fun GlassHeaderLayout(
    modifier: Modifier = Modifier,
    header: @Composable (modifier: Modifier, backdrop: Backdrop?) -> Unit,
    content: @Composable (topInset: Dp) -> Unit,
) {
    val background = MaterialTheme.colorScheme.background
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val wash = headerGlassWash()
    val liveBackdrop = rememberLayerBackdrop {
        drawRect(background)
        // Screens whose content starts below the header (Friends) gave the glass only flat background.
        drawRect(wash, size = androidx.compose.ui.geometry.Size(size.width, headerHeightPx.toFloat()))
        drawContent()
    }
    val lightweight = LocalGlassQuality.current == GlassQuality.REDUCED
    val staticBackdrop = rememberStaticGlassBackdrop()
    val backdrop: Backdrop? = if (lightweight) staticBackdrop else liveBackdrop
    val glass = isLiquidGlassBackdropSupported() && backdrop != null
    val headerHeight = with(LocalDensity.current) { headerHeightPx.toDp() }
    Box(modifier) {
        Box(
            Modifier
                .fillMaxSize()
                .liquidGlassSource(if (glass && !lightweight) liveBackdrop else null)
                .padding(top = if (glass) 0.dp else headerHeight),
        ) {
            content(if (glass) headerHeight else 0.dp)
        }
        header(
            Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { if (it.height != headerHeightPx) headerHeightPx = it.height },
            if (glass) backdrop else null,
        )
    }
}
