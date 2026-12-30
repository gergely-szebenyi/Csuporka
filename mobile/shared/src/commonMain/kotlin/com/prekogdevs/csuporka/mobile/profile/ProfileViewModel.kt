package com.prekogdevs.csuporka.mobile.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.auth.AuthRepository
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdInfo
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.household.InvitedHousehold
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import com.prekogdevs.csuporka.mobile.domain.user.Profile
import com.prekogdevs.csuporka.mobile.notifications.NotificationRepository
import com.prekogdevs.csuporka.mobile.notifications.NotificationSettings
import com.prekogdevs.csuporka.mobile.recipes.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property content `null` before the first successful load.
 * @property isRefreshing whether the running load was started by pulling the screen down.
 * @property error why the last load failed; `null` when it succeeded.
 * @property invitation the scanned invite that waits for the user's answer.
 */
internal data class ProfileState(
    val content: ProfileContent? = null,
    val isRefreshing: Boolean = false,
    val error: DataError? = null,
    val invitation: Invitation? = null,
    val isDeleteDialogOpen: Boolean = false,
    val isDeleting: Boolean = false,
)

internal data class ProfileContent(
    val profile: Profile,
    val household: HouseholdInfo,
    val recipeCount: Int,
    val reminder: NotificationSettings,
)

/** @property error why joining failed; `null` while joining. */
internal data class Invitation(
    val code: InviteCode,
    val household: InvitedHousehold,
    val isJoining: Boolean = false,
    val error: DataError? = null,
)

internal sealed interface ProfileAction {
    /** The screen appeared, for the first time or again. */
    data object OnShow : ProfileAction
    data object OnRefresh : ProfileAction
    data object OnRetryClick : ProfileAction

    /** The scanner came back with an invite. */
    data class OnInviteScanned(val code: InviteCode) : ProfileAction
    data object OnJoinConfirm : ProfileAction
    data object OnJoinDismiss : ProfileAction
    data object OnDeleteClick : ProfileAction
    data object OnDeleteConfirm : ProfileAction
    data object OnDeleteDismiss : ProfileAction
    data object OnSignOutClick : ProfileAction
}

internal sealed interface ProfileEvent {
    /** The scanned invite could not be loaded. */
    data object InviteFailed : ProfileEvent
    data object DeleteFailed : ProfileEvent
}

/** It loads on [ProfileAction.OnShow]. Without a session the app leaves the profile by itself. */
internal class ProfileViewModel(
    private val profiles: ProfileRepository,
    private val households: HouseholdRepository,
    private val recipes: RecipeRepository,
    private val notifications: NotificationRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loading: Job? = null

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.OnShow, ProfileAction.OnRetryClick -> load(isRefreshing = false)
            ProfileAction.OnRefresh -> load(isRefreshing = true)
            is ProfileAction.OnInviteScanned -> showInvitation(action.code)
            ProfileAction.OnJoinConfirm -> join()
            // While joining it is too late to change one's mind.
            ProfileAction.OnJoinDismiss -> _state.update { if (it.invitation?.isJoining == true) it else it.copy(invitation = null) }
            ProfileAction.OnDeleteClick -> _state.update { it.copy(isDeleteDialogOpen = !it.isDeleting) }
            ProfileAction.OnDeleteConfirm -> deleteAccount()
            ProfileAction.OnDeleteDismiss -> _state.update { it.copy(isDeleteDialogOpen = false) }
            ProfileAction.OnSignOutClick -> viewModelScope.launch { auth.signOut() }
        }
    }

    private fun load(isRefreshing: Boolean) {
        loading?.cancel()
        // With a profile on the screen, the message of a failed reload stays until a reload succeeds.
        _state.update { it.copy(isRefreshing = isRefreshing, error = if (it.content == null) null else it.error) }
        loading = viewModelScope.launch {
            getContent()
                .onSuccess { content -> _state.update { it.copy(content = content, isRefreshing = false, error = null) } }
                .onFailure { error -> _state.update { it.copy(isRefreshing = false, error = error) } }
        }
    }

    private suspend fun getContent(): Result<ProfileContent, DataError> = coroutineScope {
        val profile = async { profiles.getProfile() }
        val household = async { households.getHousehold() }
        val all = async { recipes.getRecipes() }
        val reminder = async { notifications.getSettings() }
        Result.Success(
            ProfileContent(
                profile = when (val result = profile.await()) {
                    is Result.Error -> return@coroutineScope result
                    is Result.Success -> result.data
                },
                household = when (val result = household.await()) {
                    is Result.Error -> return@coroutineScope result
                    is Result.Success -> result.data
                },
                recipeCount = when (val result = all.await()) {
                    is Result.Error -> return@coroutineScope result
                    is Result.Success -> result.data.size
                },
                reminder = when (val result = reminder.await()) {
                    is Result.Error -> return@coroutineScope result
                    is Result.Success -> result.data
                },
            ),
        )
    }

    private fun showInvitation(code: InviteCode) {
        viewModelScope.launch {
            households.getInvitedHousehold(code)
                .onSuccess { household -> _state.update { it.copy(invitation = Invitation(code, household)) } }
                .onFailure { _events.send(ProfileEvent.InviteFailed) }
        }
    }

    private fun join() {
        val invitation = _state.value.invitation ?: return
        if (invitation.isJoining) return
        _state.update { it.copy(invitation = invitation.copy(isJoining = true, error = null)) }
        viewModelScope.launch {
            households.join(invitation.code)
                .onSuccess {
                    _state.update { it.copy(invitation = null) }
                    load(isRefreshing = false)
                }
                .onFailure { error -> _state.update { it.copy(invitation = invitation.copy(error = error)) } }
        }
    }

    private fun deleteAccount() {
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleteDialogOpen = false, isDeleting = true) }
        viewModelScope.launch {
            profiles.deleteAccount()
                .onSuccess { auth.signOut() }
                .onFailure { _events.send(ProfileEvent.DeleteFailed) }
            _state.update { it.copy(isDeleting = false) }
        }
    }
}
