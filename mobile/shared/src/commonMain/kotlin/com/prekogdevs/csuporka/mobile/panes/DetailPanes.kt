package com.prekogdevs.csuporka.mobile.panes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPanes

/** Whether a screen can stand beside the one it was opened from. `AppNavigation` provides it. */
internal val LocalHasPanes = compositionLocalOf { false }

/** Under this key the first screen's entry keeps what is open beside it. */
private const val OPEN_PANE = "openPane"

/**
 * The screen of [entry] with what the user opened from it: beside it in a wide window, and as a
 * destination of its own in a narrow one, which [navigateTo] opens. What is open stays open when
 * the window is resized.
 *
 * [first] and [detail] get the functions that open and close. What is open is a text, such as an ID,
 * because an entry saves simple values. [beside] stands there while nothing is open.
 */
@Composable
internal fun DetailPanes(
    navController: NavHostController,
    entry: NavBackStackEntry,
    navigateTo: (opened: String) -> Unit,
    detail: @Composable (opened: String, close: () -> Unit) -> Unit,
    beside: (@Composable () -> Unit)? = null,
    first: @Composable (open: (String) -> Unit) -> Unit,
) {
    val hasPanes = LocalHasPanes.current
    val savedOpen by entry.savedStateHandle.getStateFlow<String?>(OPEN_PANE, null).collectAsStateWithLifecycle()
    val opened = savedOpen
    val viewModels = viewModel { PaneViewModels() }
    remember(viewModels, opened) { viewModels.show(opened) }
    val close = { entry.closePane() }

    LaunchedEffect(hasPanes, opened) {
        if (!hasPanes && opened != null && navController.currentBackStackEntry == entry) {
            close()
            navigateTo(opened)
        }
    }
    val second: (@Composable () -> Unit)? = when {
        !hasPanes -> null
        opened == null -> beside
        else -> {
            {
                key(opened) {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides viewModels) { detail(opened, close) }
                }
            }
        }
    }
    AppPanes(second) {
        first { value -> if (hasPanes) entry.savedStateHandle[OPEN_PANE] = value else navigateTo(value) }
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = hasPanes && opened != null,
        onBackCompleted = close,
    )
}

/**
 * In the destination that a narrow window uses for [opened]: when the window gets wide, it leaves
 * and opens beside the screen below it.
 */
@Composable
internal fun MoveToPaneWhenWide(navController: NavHostController, entry: NavBackStackEntry, opened: String) {
    val hasPanes = LocalHasPanes.current
    LaunchedEffect(hasPanes) {
        if (hasPanes && navController.currentBackStackEntry == entry) {
            navController.previousBackStackEntry?.savedStateHandle?.set(OPEN_PANE, opened)
            navController.popBackStack()
        }
    }
}

/** Closes what is open beside the screen of this entry, for a screen that covers both. */
internal fun NavBackStackEntry.closePane() {
    savedStateHandle[OPEN_PANE] = null
}

/** Holds the ViewModels of what is open, until it closes or something else opens. */
private class PaneViewModels : ViewModel(), ViewModelStoreOwner {

    override val viewModelStore = ViewModelStore()
    private var shown: String? = null

    fun show(opened: String?) {
        if (opened != shown) viewModelStore.clear()
        shown = opened
    }

    override fun onCleared() = viewModelStore.clear()
}
