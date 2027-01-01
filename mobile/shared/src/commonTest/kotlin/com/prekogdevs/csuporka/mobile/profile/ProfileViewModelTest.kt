package com.prekogdevs.csuporka.mobile.profile

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.auth.FakeAuthRepository
import com.prekogdevs.csuporka.mobile.auth.SessionState
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.notifications.FakeNotificationRepository
import com.prekogdevs.csuporka.mobile.notifications.NotificationSettings
import com.prekogdevs.csuporka.mobile.recipes.FakeRecipeRepository
import com.prekogdevs.csuporka.mobile.recipes.summaries
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val account = FakeAccountRepository()
    private val recipes = FakeRecipeRepository()
    private val notifications = FakeNotificationRepository()
    private val auth = FakeAuthRepository()
    private val code = InviteCode("abc123")
    private val content = ProfileContent(testProfile, personalHousehold, recipeCount = 2, reminder = NotificationSettings())

    private lateinit var scope: CoroutineScope
    private lateinit var viewModel: ProfileViewModel
    private val events = mutableListOf<ProfileEvent>()
    private val state get() = viewModel.state.value

    @BeforeTest
    fun setUp() {
        val dispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(dispatcher)
        scope = CoroutineScope(dispatcher)
        recipes.recipes = Result.Success(summaries("Lecsó", "Rántott hal"))
        viewModel = ProfileViewModel(account, account, recipes, notifications, auth)
        scope.launch { viewModel.events.collect { events += it } }
    }

    @AfterTest
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun act(vararg actions: ProfileAction) = actions.forEach(viewModel::onAction)

    @Test
    fun firstLoad_isLoadingAndThenShowsTheProfile() {
        val hold = CompletableDeferred<Unit>()
        account.hold = hold
        act(ProfileAction.OnShow)
        assertThat(state).isEqualTo(ProfileState())
        hold.complete(Unit)
        assertThat(state).isEqualTo(ProfileState(content = content))
    }

    @Test
    fun anyFailedPart_failsTheLoad() {
        recipes.recipes = Result.Error(DataError.NoConnection)
        act(ProfileAction.OnShow)
        assertThat(state).isEqualTo(ProfileState(error = DataError.NoConnection))
        recipes.recipes = Result.Success(summaries("Lecsó", "Rántott hal"))
        account.household = Result.Error(DataError.Server)
        act(ProfileAction.OnRetryClick)
        assertThat(state.error).isEqualTo(DataError.Server)
        account.household = Result.Success(personalHousehold)
        act(ProfileAction.OnRetryClick)
        assertThat(state).isEqualTo(ProfileState(content = content))
    }

    @Test
    fun theLoadWaitsForEveryPart() {
        val holds = List(3) { CompletableDeferred<Unit>() }
        account.hold = holds[0]
        recipes.hold = holds[1]
        notifications.hold = holds[2]
        act(ProfileAction.OnShow)
        holds.forEach { hold ->
            assertThat(state.content).isNull()
            hold.complete(Unit)
        }
        assertThat(state.content?.recipeCount).isEqualTo(2)
    }

    @Test
    fun aFailedReminder_failsTheLoad() {
        notifications.settings = Result.Error(DataError.Server)
        act(ProfileAction.OnShow)
        assertThat(state).isEqualTo(ProfileState(error = DataError.Server))
    }

    @Test
    fun aNewLoad_stopsTheRunningOne() {
        val first = CompletableDeferred<Unit>().also { account.hold = it }
        account.profile = Result.Error(DataError.Timeout)
        act(ProfileAction.OnShow)
        val second = CompletableDeferred<Unit>().also { account.hold = it }
        account.profile = Result.Success(testProfile)
        act(ProfileAction.OnShow)
        second.complete(Unit)
        first.complete(Unit)
        assertThat(state).isEqualTo(ProfileState(content = content))
    }

    @Test
    fun theFailureOfARefresh_staysUntilOneSucceeds() {
        act(ProfileAction.OnShow)
        account.profile = Result.Error(DataError.Timeout)
        act(ProfileAction.OnRefresh)
        val hold = CompletableDeferred<Unit>().also { account.hold = it }
        account.profile = Result.Success(testProfile)
        act(ProfileAction.OnRefresh)
        assertThat(state.error).isEqualTo(DataError.Timeout)
        assertThat(state.isRefreshing).isTrue()
        hold.complete(Unit)
        assertThat(state.error).isNull()
        assertThat(state.isRefreshing).isFalse()
    }

    @Test
    fun theFailureOfTheFirstLoad_goesAwayWithTheNextTry() {
        account.profile = Result.Error(DataError.Timeout)
        act(ProfileAction.OnShow)
        account.hold = CompletableDeferred()
        act(ProfileAction.OnRetryClick)
        assertThat(state).isEqualTo(ProfileState())
    }

    @Test
    fun withoutAnInvitation_joiningDoesNothing() {
        act(ProfileAction.OnJoinConfirm)
        assertThat(state).isEqualTo(ProfileState())
        assertThat(account.joined).isEmpty()
    }

    @Test
    fun failedRefresh_keepsTheProfile() {
        act(ProfileAction.OnShow)
        account.profile = Result.Error(DataError.Timeout)
        act(ProfileAction.OnRefresh)
        assertThat(state).isEqualTo(ProfileState(content = content, error = DataError.Timeout))
    }

    @Test
    fun scannedInvite_joinsOnlyAfterTheConfirmation() {
        act(ProfileAction.OnShow, ProfileAction.OnInviteScanned(code))
        assertThat(state.invitation).isEqualTo(Invitation(code, invitedHousehold))
        assertThat(account.joined).isEmpty()
        account.household = Result.Success(sharedHousehold)
        act(ProfileAction.OnJoinConfirm)
        assertThat(account.joined).containsExactly(code)
        assertThat(state).isEqualTo(ProfileState(content = content.copy(household = sharedHousehold)))
    }

    @Test
    fun cancelledInvite_changesNothing() {
        act(ProfileAction.OnShow, ProfileAction.OnInviteScanned(code), ProfileAction.OnJoinDismiss)
        assertThat(state).isEqualTo(ProfileState(content = content))
        assertThat(account.joined).isEmpty()
    }

    @Test
    fun whileJoining_aSecondTapAndDismissingDoNothing() {
        act(ProfileAction.OnInviteScanned(code))
        val hold = CompletableDeferred<Unit>()
        account.hold = hold
        act(ProfileAction.OnJoinConfirm, ProfileAction.OnJoinConfirm, ProfileAction.OnJoinDismiss)
        assertThat(state.invitation!!.isJoining).isTrue()
        account.change = Result.Error(DataError.NoConnection)
        hold.complete(Unit)
        assertThat(account.joined).containsExactly(code)
    }

    @Test
    fun failedJoin_keepsTheInvitation() {
        act(ProfileAction.OnInviteScanned(code))
        account.change = Result.Error(DataError.NoConnection)
        act(ProfileAction.OnJoinConfirm)
        assertThat(state.invitation).isEqualTo(Invitation(code, invitedHousehold, error = DataError.NoConnection))
        assertThat(state.invitation?.error).isEqualTo(DataError.NoConnection)
    }

    @Test
    fun inviteThatCannotBeLoaded_isReported() {
        account.invited = Result.Error(DataError.NotFound)
        act(ProfileAction.OnInviteScanned(code))
        assertThat(state.invitation).isNull()
        assertThat(events).containsExactly(ProfileEvent.InviteFailed)
    }

    @Test
    fun account_isDeletedOnlyAfterTheConfirmation() {
        act(ProfileAction.OnDeleteClick)
        assertThat(state.isDeleteDialogOpen).isTrue()
        act(ProfileAction.OnDeleteDismiss)
        assertThat(state.isDeleteDialogOpen).isFalse()
        assertThat(account.deletions).isEqualTo(0)
        act(ProfileAction.OnDeleteClick, ProfileAction.OnDeleteConfirm)
        assertThat(account.deletions).isEqualTo(1)
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
    }

    @Test
    fun aSecondTap_doesNotDeleteTheAccountAgain() {
        val hold = CompletableDeferred<Unit>().also { account.hold = it }
        act(ProfileAction.OnDeleteClick, ProfileAction.OnDeleteConfirm, ProfileAction.OnDeleteConfirm)
        assertThat(state.isDeleting).isTrue()
        act(ProfileAction.OnDeleteClick)
        assertThat(state.isDeleteDialogOpen).isFalse()
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_IN)
        hold.complete(Unit)
        assertThat(account.deletions).isEqualTo(1)
        assertThat(state.isDeleting).isFalse()
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
    }

    @Test
    fun theDeletion_runsUntilTheSignOutEnds() {
        val hold = CompletableDeferred<Unit>().also { auth.hold = it }
        act(ProfileAction.OnDeleteClick, ProfileAction.OnDeleteConfirm)
        assertThat(state.isDeleting).isTrue()
        hold.complete(Unit)
        assertThat(state.isDeleting).isFalse()
    }

    @Test
    fun aScannedInvite_waitsForItsHousehold() {
        val hold = CompletableDeferred<Unit>().also { account.hold = it }
        act(ProfileAction.OnInviteScanned(code))
        assertThat(state.invitation).isNull()
        hold.complete(Unit)
        assertThat(state.invitation?.household?.name).isEqualTo("Teszt család")
    }

    @Test
    fun signOut_endsTheSessionAtOnce() {
        act(ProfileAction.OnSignOutClick)
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
        assertThat(account.deletions).isEqualTo(0)
    }

    @Test
    fun failedDeletion_isReported() {
        account.change = Result.Error(DataError.Server)
        act(ProfileAction.OnDeleteClick, ProfileAction.OnDeleteConfirm)
        assertThat(events).containsExactly(ProfileEvent.DeleteFailed)
        assertThat(state).isEqualTo(ProfileState())
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_IN)
    }
}
