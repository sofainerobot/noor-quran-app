package com.example.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

/**
 * Re-tap-active-tab scroll-to-top WITHOUT Compose state.
 *
 * The old design incremented an Int state in the root composable, which
 * recomposed the whole tree (scaffold, nav bar, current screen and every
 * visible row) before the scroll even started — that full recomposition
 * plus a short scroll animation was the lag felt on weak phones.
 *
 * This bus is a plain object: trigger() calls the active screen's handler
 * directly, zero recomposition, and the jump is always instant
 * (scrollToItem, never animateScrollToItem).
 */
class ScrollToTopBus {
    internal var handler: (() -> Unit)? = null

    fun trigger() {
        handler?.invoke()
    }
}

@Composable
fun RegisterScrollToTop(bus: ScrollToTopBus?, listState: LazyListState) {
    if (bus == null) return
    val scope = rememberCoroutineScope()
    DisposableEffect(bus, listState) {
        val h: () -> Unit = {
            scope.launch { listState.scrollToItem(0) }
        }
        bus.handler = h
        onDispose {
            if (bus.handler === h) bus.handler = null
        }
    }
}

@Composable
fun RegisterScrollToTop(bus: ScrollToTopBus?, scrollState: androidx.compose.foundation.ScrollState) {
    if (bus == null) return
    val scope = rememberCoroutineScope()
    DisposableEffect(bus, scrollState) {
        val h: () -> Unit = {
            scope.launch { scrollState.scrollTo(0) }
        }
        bus.handler = h
        onDispose {
            if (bus.handler === h) bus.handler = null
        }
    }
}
