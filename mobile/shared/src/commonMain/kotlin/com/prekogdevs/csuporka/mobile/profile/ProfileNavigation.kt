package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.notifications.NotificationSettingsRoot
import com.prekogdevs.csuporka.mobile.panes.DetailPanes
import com.prekogdevs.csuporka.mobile.panes.MoveToPaneWhenWide
import kotlinx.serialization.Serializable

/** The graph of the Profil tab. */
@Serializable
data object ProfileGraph

/** The first screen of the Profil tab. */
@Serializable
data object ProfileRoute

@Serializable
internal data object CreateHouseholdRoute

@Serializable
internal data object NotificationSettingsRoute

@Serializable
internal data object InviteRoute

/** The scanner of an invite. It fills the whole window, so it covers the tabs and the system bars. */
@Serializable
internal data object ScannerRoute

/** Under this key the scanner leaves the invite code for the profile. */
private const val SCANNED_INVITE = "scannedInvite"

/** What is open beside the profile: only the notification settings can be. */
private const val NOTIFICATIONS = "notifications"

/**
 * Adds the Profil tab's screens to the navigation graph.
 * [onOpenRecipes] opens the recipe collection.
 * [extraDestinations] are added inside the tab's graph: the recipe screens, which are a feature of
 * their own.
 *
 * Each screen leaves with its own route, so that a second tap on Back, while the screen is still
 * disappearing, does not leave the next one too.
 */
internal fun NavGraphBuilder.profileGraph(
    navController: NavHostController,
    onOpenRecipes: () -> Unit,
    extraDestinations: NavGraphBuilder.() -> Unit = {},
) {
    navigation<ProfileGraph>(startDestination = ProfileRoute) {
        composable<ProfileRoute> { entry ->
            val scanned by entry.savedStateHandle.getStateFlow<String?>(SCANNED_INVITE, null).collectAsStateWithLifecycle()
            // Counts the settings saved beside the profile, which shows them too.
            var savedSettings by remember { mutableIntStateOf(0) }
            DetailPanes(
                navController = navController,
                entry = entry,
                navigateTo = { navController.navigate(NotificationSettingsRoute) { launchSingleTop = true } },
                detail = { _, close -> NotificationSettingsRoot(onBackClick = close, onSaved = { savedSettings++ }) },
            ) { open ->
                ProfileRoot(
                    scannedInvite = scanned?.let(::InviteCode),
                    onInviteTaken = { entry.savedStateHandle[SCANNED_INVITE] = null },
                    onOpenRecipes = onOpenRecipes,
                    onOpenNotifications = { open(NOTIFICATIONS) },
                    onCreateHousehold = { navController.navigate(CreateHouseholdRoute) { launchSingleTop = true } },
                    onScanInvite = { navController.navigate(ScannerRoute) { launchSingleTop = true } },
                    onInvite = { navController.navigate(InviteRoute) { launchSingleTop = true } },
                    savedSettings = savedSettings,
                )
            }
        }
        composable<CreateHouseholdRoute> {
            CreateHouseholdRoot(onClose = { navController.popBackStack<CreateHouseholdRoute>(inclusive = true) })
        }
        composable<NotificationSettingsRoute> { entry ->
            MoveToPaneWhenWide(navController, entry, opened = NOTIFICATIONS)
            NotificationSettingsRoot(onBackClick = { navController.popBackStack<NotificationSettingsRoute>(inclusive = true) })
        }
        composable<InviteRoute> {
            InviteRoot(onBackClick = { navController.popBackStack<InviteRoute>(inclusive = true) })
        }
        composable<ScannerRoute> {
            ScannerRoot(
                onClose = { navController.popBackStack<ScannerRoute>(inclusive = true) },
                onInviteFound = { code ->
                    navController.leaveInvite(code)
                    navController.popBackStack<ScannerRoute>(inclusive = true)
                },
            )
        }
        extraDestinations()
    }
}

/** Leaves the scanned invite [code] for the profile, which asks the user about it. */
internal fun NavHostController.leaveInvite(code: InviteCode) {
    getBackStackEntry<ProfileRoute>().savedStateHandle[SCANNED_INVITE] = code.value
}
