package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBrandTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppDialog
import com.prekogdevs.csuporka.mobile.designsystem.component.AppListRow
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPullToRefresh
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSectionHeader
import com.prekogdevs.csuporka.mobile.designsystem.component.AppToastHost
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonSize
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.ListRowTone
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.Household
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdId
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdInfo
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdMember
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.user.Profile
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import com.prekogdevs.csuporka.mobile.notifications.NotificationSettings
import com.prekogdevs.csuporka.mobile.notifications.asClock
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.household_create
import com.prekogdevs.csuporka.mobile.resources.household_invite
import com.prekogdevs.csuporka.mobile.resources.household_join
import com.prekogdevs.csuporka.mobile.resources.household_member_count
import com.prekogdevs.csuporka.mobile.resources.household_personal
import com.prekogdevs.csuporka.mobile.resources.household_title
import com.prekogdevs.csuporka.mobile.resources.join_invite_failed
import com.prekogdevs.csuporka.mobile.resources.notifications_off
import com.prekogdevs.csuporka.mobile.resources.notifications_title
import com.prekogdevs.csuporka.mobile.resources.profile_delete
import com.prekogdevs.csuporka.mobile.resources.profile_delete_body_personal
import com.prekogdevs.csuporka.mobile.resources.profile_delete_body_shared
import com.prekogdevs.csuporka.mobile.resources.profile_delete_cancel
import com.prekogdevs.csuporka.mobile.resources.profile_delete_failed
import com.prekogdevs.csuporka.mobile.resources.profile_delete_title
import com.prekogdevs.csuporka.mobile.resources.profile_load_failed
import com.prekogdevs.csuporka.mobile.resources.profile_loading
import com.prekogdevs.csuporka.mobile.resources.profile_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.profile_sign_out
import com.prekogdevs.csuporka.mobile.resources.recipes_title
import com.prekogdevs.csuporka.mobile.resources.tab_profile
import kotlin.uuid.Uuid
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * [scannedInvite] is the invite that the scanner came back with; [onInviteTaken] says that it has
 * been read, so that it is not shown again.
 */
@Composable
internal fun ProfileRoot(
    scannedInvite: InviteCode?,
    onInviteTaken: () -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenNotifications: () -> Unit,
    onCreateHousehold: () -> Unit,
    onScanInvite: () -> Unit,
    onInvite: () -> Unit,
    savedSettings: Int = 0,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    EventEffect(viewModel.events) { event ->
        val failure = when (event) {
            ProfileEvent.InviteFailed -> Res.string.join_invite_failed
            ProfileEvent.DeleteFailed -> Res.string.profile_delete_failed
        }
        scope.launch {
            // The newest failure replaces the toast of the one before.
            toasts.currentSnackbarData?.dismiss()
            toasts.showSnackbar(getString(failure))
        }
    }
    // Runs each time the screen appears, also when the user comes back to it, and after each
    // of the [savedSettings] beside it.
    LaunchedEffect(viewModel, savedSettings) { viewModel.onAction(ProfileAction.OnShow) }
    LaunchedEffect(viewModel, scannedInvite) {
        if (scannedInvite != null) {
            viewModel.onAction(ProfileAction.OnInviteScanned(scannedInvite))
            onInviteTaken()
        }
    }
    ProfileScreen(state, viewModel::onAction, onOpenRecipes, onOpenNotifications, onCreateHousehold, onScanInvite, onInvite, toasts)
}

/** The user, their household and the way to their recipes and settings (Figma 6.1, 6.2, 6.6 and 6.7). */
@Composable
internal fun ProfileScreen(
    state: ProfileState,
    onAction: (ProfileAction) -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenNotifications: () -> Unit,
    onCreateHousehold: () -> Unit,
    onScanInvite: () -> Unit,
    onInvite: () -> Unit,
    toasts: SnackbarHostState = remember { SnackbarHostState() },
) {
    val content = state.content
    // Remembered here, so that the screen keeps its place while another state is shown.
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize()) {
        AppPage(topBar = { AppBrandTopBar() }) {
            if (content == null) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    AppPageTitle(title = stringResource(Res.string.tab_profile))
                    if (state.error == null) {
                        AppLoading(caption = stringResource(Res.string.profile_loading))
                    } else {
                        AppLoadFailed(
                            title = stringResource(Res.string.profile_load_failed),
                            error = state.error,
                            onRetryClick = { onAction(ProfileAction.OnRetryClick) },
                        )
                    }
                }
            } else {
                AppPullToRefresh(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onAction(ProfileAction.OnRefresh) },
                ) {
                    Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                        ProfileCard(content.profile)
                        if (state.error != null) RefreshFailed()
                        HouseholdSection(content.household, onCreateHousehold, onScanInvite, onInvite)
                        AppListRow(
                            title = stringResource(Res.string.recipes_title),
                            icon = CsuporkaIcons.book,
                            onClick = onOpenRecipes,
                            modifier = Modifier.padding(top = CsuporkaTheme.spacing.space18),
                            value = content.recipeCount.toString(),
                        )
                        AppListRow(
                            title = stringResource(Res.string.notifications_title),
                            icon = CsuporkaIcons.bell,
                            onClick = onOpenNotifications,
                            value = if (content.reminder.isEnabled) {
                                content.reminder.time.asClock()
                            } else {
                                stringResource(Res.string.notifications_off)
                            },
                        )
                        AppListRow(
                            title = stringResource(Res.string.profile_sign_out),
                            icon = CsuporkaIcons.out,
                            onClick = { onAction(ProfileAction.OnSignOutClick) },
                            modifier = Modifier.padding(top = CsuporkaTheme.spacing.space18),
                            showChevron = false,
                        )
                        AppListRow(
                            title = stringResource(Res.string.profile_delete),
                            icon = CsuporkaIcons.trash,
                            onClick = { onAction(ProfileAction.OnDeleteClick) },
                            modifier = Modifier.padding(bottom = CsuporkaTheme.spacing.space24),
                            showChevron = false,
                            tone = ListRowTone.Danger,
                        )
                    }
                }
            }
        }
        AppToastHost(
            hostState = toasts,
            modifier = Modifier.align(Alignment.BottomCenter),
            bottomOffset = CsuporkaTheme.spacing.space12,
        )
    }
    if (state.invitation != null) {
        JoinSheet(
            invitation = state.invitation,
            recipeCount = content?.recipeCount ?: 0,
            onJoin = { onAction(ProfileAction.OnJoinConfirm) },
            onDismiss = { onAction(ProfileAction.OnJoinDismiss) },
        )
    }
    if (state.isDeleteDialogOpen && content != null) {
        AppDialog(
            title = stringResource(Res.string.profile_delete_title),
            body = stringResource(
                when (content.household.household) {
                    is Household.Personal -> Res.string.profile_delete_body_personal
                    is Household.Shared -> Res.string.profile_delete_body_shared
                },
            ),
            confirmLabel = stringResource(Res.string.profile_delete),
            cancelLabel = stringResource(Res.string.profile_delete_cancel),
            onConfirm = { onAction(ProfileAction.OnDeleteConfirm) },
            onCancel = { onAction(ProfileAction.OnDeleteDismiss) },
        )
    }
}

@Composable
private fun RefreshFailed() {
    AppNote(
        text = stringResource(Res.string.profile_refresh_failed),
        modifier = Modifier.fillMaxWidth().padding(
            start = CsuporkaTheme.layout.contentInset,
            top = CsuporkaTheme.spacing.space14,
            end = CsuporkaTheme.spacing.space16,
        ),
        tone = NoteTone.Rust,
    )
}

/** On their own the user can create or join a household; in a shared one they can invite. */
@Composable
private fun HouseholdSection(
    info: HouseholdInfo,
    onCreateHousehold: () -> Unit,
    onScanInvite: () -> Unit,
    onInvite: () -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val inset = Modifier.padding(
        start = CsuporkaTheme.layout.contentInset,
        top = spacing.space10,
        end = spacing.space16,
    )
    when (val household = info.household) {
        is Household.Personal -> {
            AppSectionHeader(title = stringResource(Res.string.household_title))
            DashedBox(text = stringResource(Res.string.household_personal), modifier = inset) {
                AppButton(
                    text = stringResource(Res.string.household_create),
                    onClick = onCreateHousehold,
                    modifier = Modifier.fillMaxWidth(),
                    size = ButtonSize.Small,
                    icon = CsuporkaIcons.users,
                )
                AppButton(
                    text = stringResource(Res.string.household_join),
                    onClick = onScanInvite,
                    modifier = Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Secondary,
                    size = ButtonSize.Small,
                    icon = CsuporkaIcons.scan,
                )
            }
        }
        is Household.Shared -> {
            AppSectionHeader(
                title = household.name,
                count = stringResource(Res.string.household_member_count, info.members.size),
            )
            Members(info.members, inset)
            AppButton(
                text = stringResource(Res.string.household_invite),
                onClick = onInvite,
                modifier = Modifier.padding(
                    start = CsuporkaTheme.layout.contentInset,
                    top = spacing.space14,
                    end = spacing.space16,
                ),
                variant = ButtonVariant.Secondary,
                size = ButtonSize.Small,
                icon = CsuporkaIcons.qr,
            )
        }
    }
}

private val previewUser = HouseholdMember("Teszt Elek", isCurrentUser = true)
private val previewPersonal = ProfileContent(
    profile = Profile("Teszt Elek", "teszt.elek@example.com", SignInProvider.GOOGLE),
    household = HouseholdInfo(Household.Personal(HouseholdId(Uuid.NIL)), listOf(previewUser)),
    recipeCount = 14,
    reminder = NotificationSettings(),
)
private val previewShared = previewPersonal.copy(
    household = HouseholdInfo(
        Household.Shared(HouseholdId(Uuid.NIL), "Teszt család"),
        listOf(previewUser, HouseholdMember("Teszt Anna"), HouseholdMember("Teszt Márk")),
    ),
)

@Composable
private fun ProfilePreview(state: ProfileState, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(700.dp)) {
            ProfileScreen(
                state = state,
                onAction = {},
                onOpenRecipes = {},
                onOpenNotifications = {},
                onCreateHousehold = {},
                onScanInvite = {},
                onInvite = {},
            )
        }
    }
}

@Preview(name = "Profile, on their own, light")
@Composable
private fun PersonalLightPreview() = ProfilePreview(ProfileState(previewPersonal), darkTheme = false)

@Preview(name = "Profile, on their own, dark")
@Composable
private fun PersonalDarkPreview() = ProfilePreview(ProfileState(previewPersonal), darkTheme = true)

@Preview(name = "Profile, shared household, light")
@Composable
private fun SharedLightPreview() = ProfilePreview(ProfileState(previewShared), darkTheme = false)

@Preview(name = "Profile, shared household, dark")
@Composable
private fun SharedDarkPreview() = ProfilePreview(ProfileState(previewShared), darkTheme = true)

@Preview(name = "Profile, failed, light")
@Composable
private fun FailedLightPreview() = ProfilePreview(ProfileState(error = DataError.NoConnection), darkTheme = false)
