package com.prekogdevs.csuporka.mobile.profile

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HouseholdViewModelsTest {

    private val account = FakeAccountRepository()
    private val code = InviteCode("abc123")
    private lateinit var dispatcher: TestDispatcher
    private lateinit var scope: CoroutineScope

    @BeforeTest
    fun setUp() {
        dispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(dispatcher)
        scope = CoroutineScope(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun create_sendsTheTrimmedNameOnce() {
        val viewModel = CreateHouseholdViewModel(account)
        val events = mutableListOf<CreateHouseholdEvent>()
        scope.launch { viewModel.events.collect { events += it } }
        repeat(2) { viewModel.onAction(CreateHouseholdAction.OnCreateClick(" Teszt család ")) }
        assertThat(account.created).containsExactly("Teszt család")
        assertThat(events).containsExactly(CreateHouseholdEvent.Created)
    }

    @Test
    fun create_isCreatingUntilTheAnswer() {
        val hold = CompletableDeferred<Unit>().also { account.hold = it }
        account.change = Result.Error(DataError.NoConnection)
        val viewModel = CreateHouseholdViewModel(account)
        viewModel.onAction(CreateHouseholdAction.OnCreateClick("A"))
        assertThat(viewModel.state.value).isEqualTo(CreateHouseholdState(isCreating = true))
        hold.complete(Unit)
        assertThat(viewModel.state.value.error).isEqualTo(DataError.NoConnection)
    }

    @Test
    fun create_doesNotSendAWrongName() {
        val viewModel = CreateHouseholdViewModel(account)
        listOf(" ", "a".repeat(51)).forEach { viewModel.onAction(CreateHouseholdAction.OnCreateClick(it)) }
        assertThat(account.created).isEmpty()
        viewModel.onAction(CreateHouseholdAction.OnCreateClick("a".repeat(50)))
        assertThat(account.created).containsExactly("a".repeat(50))
    }

    @Test
    fun create_canBeRepeatedAfterAFailure() {
        val viewModel = CreateHouseholdViewModel(account)
        account.change = Result.Error(DataError.NoConnection)
        viewModel.onAction(CreateHouseholdAction.OnCreateClick("A"))
        assertThat(viewModel.state.value).isEqualTo(CreateHouseholdState(error = DataError.NoConnection))
        viewModel.onAction(CreateHouseholdAction.OnCreateClick("A"))
        assertThat(account.created).containsExactly("A", "A")
    }

    @Test
    fun invite_showsTheCodeOfASharedHousehold() {
        account.household = Result.Success(sharedHousehold)
        assertThat(InviteViewModel(account).state.value).isEqualTo(InviteState(Invite(code, "Teszt család")))
    }

    @Test
    fun invite_isEmptyUntilItIsLoaded() {
        val hold = CompletableDeferred<Unit>().also { account.hold = it }
        account.household = Result.Success(sharedHousehold)
        val viewModel = InviteViewModel(account)
        assertThat(viewModel.state.value).isEqualTo(InviteState())
        hold.complete(Unit)
        assertThat(viewModel.state.value.invite?.code).isEqualTo(code)
        assertThat(viewModel.state.value.invite?.householdName).isEqualTo("Teszt család")
    }

    @Test
    fun invite_needsTheHousehold() {
        account.household = Result.Error(DataError.Server)
        assertThat(InviteViewModel(account).state.value.error).isEqualTo(DataError.Server)
    }

    @Test
    fun invite_canBeLoadedAgainAfterAFailure() {
        account.household = Result.Success(sharedHousehold)
        account.inviteCode = Result.Error(DataError.Timeout)
        val viewModel = InviteViewModel(account)
        assertThat(viewModel.state.value).isEqualTo(InviteState(error = DataError.Timeout))
        account.inviteCode = Result.Success(code)
        viewModel.onAction(InviteAction.OnRetryClick)
        assertThat(viewModel.state.value.invite).isEqualTo(Invite(code, "Teszt család"))
    }

    @Test
    fun invite_doesNotExistInAPersonalHousehold() {
        assertThat(InviteViewModel(account).state.value).isEqualTo(InviteState(error = DataError.NotFound))
    }

    private val found = mutableListOf<ScannerEvent>()

    private fun scanner() = ScannerViewModel(account).also { viewModel ->
        scope.launch { viewModel.events.collect { found += it } }
    }

    private fun ScannerViewModel.read(text: String) = onAction(ScannerAction.OnCodeRead(text))

    @Test
    fun scanner_reportsAnInviteOnce() {
        val viewModel = scanner()
        repeat(3) { viewModel.read("csuporka://invite/abc123") }
        assertThat(found).containsExactly(ScannerEvent.InviteFound(code))
        assertThat(account.looked).containsExactly(code)
    }

    @Test
    fun scanner_ignoresCodesWhileItChecksOne() {
        val hold = CompletableDeferred<Unit>().also { account.hold = it }
        val viewModel = scanner()
        viewModel.read("csuporka://invite/abc123")
        viewModel.read("https://example.com")
        assertThat(viewModel.state.value.problem).isNull()
        assertThat(found).isEmpty()
        hold.complete(Unit)
        assertThat((found.single() as ScannerEvent.InviteFound).code.value).isEqualTo("abc123")
    }

    @Test
    fun scanner_saysAgainThatAnInviteIsUnknown() {
        val viewModel = scanner()
        account.invited = Result.Error(DataError.NotFound)
        viewModel.read("csuporka://invite/old")
        assertThat(viewModel.state.value.problem).isEqualTo(ScanProblem.UNKNOWN_INVITE)
        viewModel.read("https://example.com")
        assertThat(viewModel.state.value.problem).isEqualTo(ScanProblem.NOT_AN_INVITE)
        viewModel.read("csuporka://invite/old")
        assertThat(viewModel.state.value.problem).isEqualTo(ScanProblem.UNKNOWN_INVITE)
    }

    @Test
    fun scanner_goesOnAfterAnotherQrCode() {
        val viewModel = scanner()
        viewModel.read("https://example.com")
        assertThat(viewModel.state.value.problem).isEqualTo(ScanProblem.NOT_AN_INVITE)
        assertThat(account.looked).isEmpty()
        viewModel.read("csuporka://invite/abc123")
        assertThat(found).containsExactly(ScannerEvent.InviteFound(code))
    }

    @Test
    fun scanner_asksAboutAnUnknownInviteOnce() {
        val viewModel = scanner()
        account.invited = Result.Error(DataError.NotFound)
        repeat(3) { viewModel.read("csuporka://invite/old") }
        assertThat(viewModel.state.value.problem).isEqualTo(ScanProblem.UNKNOWN_INVITE)
        assertThat(account.looked).containsExactly(InviteCode("old"))
    }

    @Test
    fun scanner_waitsBeforeItChecksAgainAfterAFailure() {
        val viewModel = scanner()
        account.invited = Result.Error(DataError.NoConnection)
        repeat(3) { viewModel.read("csuporka://invite/abc123") }
        assertThat(viewModel.state.value.problem).isEqualTo(ScanProblem.CHECK_FAILED)
        assertThat(account.looked).containsExactly(code)
        account.invited = Result.Success(invitedHousehold)
        dispatcher.scheduler.advanceTimeBy(2_001)
        viewModel.read("csuporka://invite/abc123")
        assertThat(found).containsExactly(ScannerEvent.InviteFound(code))
    }
}
