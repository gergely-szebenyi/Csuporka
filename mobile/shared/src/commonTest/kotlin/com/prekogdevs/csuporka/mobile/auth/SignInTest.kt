package com.prekogdevs.csuporka.mobile.auth

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasLength
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.config.Environment
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** The nonce, the choice between the SDKs and the stand-in, the session and the ViewModel. */
@OptIn(ExperimentalCoroutinesApi::class)
class SignInTest {

    private val provider = FakeProviderSignIn()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun nonce_isHashedAsTheContractSays() {
        assertThat(hashNonce("abc")).isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")
        assertThat(hashNonce("")).isEqualTo("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855")
    }

    @Test
    fun nonce_isNewEachTime() {
        assertThat(createNonce()).hasLength(64)
        assertThat(createNonce()).isNotEqualTo(createNonce())
    }

    private fun configured(environment: Environment, googleId: String) = ConfiguredProviderSignIn(
        environment = environment,
        clientIds = mapOf(SignInProvider.GOOGLE to googleId, SignInProvider.APPLE to ""),
        native = lazy { provider },
    )

    @Test
    fun standIn_answersOnlyInALocalBuildWithoutAClientId() = runTest {
        val local = configured(Environment.LOCAL, googleId = "")
        assertThat(local.signIn(SignInProvider.GOOGLE, "hash", testWindow)).isInstanceOf<ProviderResult.Token>()
        listOf(Environment.STAGING, Environment.PRODUCTION).forEach { environment ->
            assertThat(configured(environment, googleId = "").signIn(SignInProvider.GOOGLE, "hash", testWindow))
                .isEqualTo(ProviderResult.Failed)
        }
        assertThat(provider.asked).isEmpty()
    }

    @Test
    fun aClientId_leadsToTheSdk() = runTest {
        provider.result = ProviderResult.Cancelled
        val local = configured(Environment.LOCAL, googleId = "id")
        assertThat(local.signIn(SignInProvider.GOOGLE, "hash", testWindow)).isEqualTo(ProviderResult.Cancelled)
        assertThat(provider.clientIds).containsExactly("id")
        assertThat(provider.nonces).containsExactly("hash")
    }

    @Test
    fun forgetting_needsAProviderThatIsSetUp() = runTest {
        configured(Environment.LOCAL, googleId = "").forgetAccount()
        assertThat(provider.forgotten).isEqualTo(0)
        configured(Environment.LOCAL, googleId = "id").forgetAccount()
        assertThat(provider.forgotten).isEqualTo(1)
    }

    @Test
    fun aProviderWithoutAnEntry_isNotSetUp() = runTest {
        val empty = ConfiguredProviderSignIn(Environment.PRODUCTION, clientIds = emptyMap(), native = lazy { provider })
        assertThat(empty.signIn(SignInProvider.APPLE, "hash", testWindow)).isEqualTo(ProviderResult.Failed)
        empty.forgetAccount()
        assertThat(provider.forgotten).isEqualTo(0)
    }

    @Test
    fun signOut_endsTheSessionAtOnce_andForgetsTheAccountEvenWhenTheScreenIsGone() = runTest(UnconfinedTestDispatcher()) {
        val hold = CompletableDeferred<Unit>().also { provider.hold = it }
        val auth = InMemoryAuthRepository(configured(Environment.LOCAL, googleId = "id"))
        auth.signIn(ProviderToken(SignInProvider.GOOGLE, "id-token", "nonce", name = null))
        val signOut = launch { auth.signOut() }
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
        signOut.cancel()
        assertThat(signOut.isCompleted).isFalse()
        hold.complete(Unit)
        assertThat(signOut.isCompleted).isTrue()
        assertThat(provider.forgotten).isEqualTo(1)
    }

    @Test
    fun session_startsAndEnds() = runTest {
        val auth = InMemoryAuthRepository(provider)
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
        val answer = auth.signIn(ProviderToken(SignInProvider.GOOGLE, "id-token", "nonce", name = null))
        assertThat(answer).isEqualTo(Result.Success(Unit))
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_IN)
        auth.signOut()
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
        assertThat(provider.forgotten).isEqualTo(1)
    }

    private val auth = FakeAuthRepository(SessionState.SIGNED_OUT)

    private fun SignInViewModel.tap(provider: SignInProvider) = onAction(SignInAction.OnProviderClick(provider, testWindow))

    @Test
    fun viewModel_handsOverTheTokenWithTheRawNonce() {
        SignInViewModel(provider, auth).tap(SignInProvider.APPLE)
        val token = auth.tokens.single()
        assertThat(token.provider).isEqualTo(SignInProvider.APPLE)
        assertThat(token.idToken).isEqualTo("id-token")
        assertThat(token.name).isEqualTo("Teszt Elek")
        assertThat(provider.nonces).containsExactly(hashNonce(token.nonce))
    }

    @Test
    fun viewModel_opensTheProviderOverTheWindowOfTheTap() {
        SignInViewModel(provider, auth).onAction(SignInAction.OnProviderClick(SignInProvider.GOOGLE, SignInWindow("activity")))
        assertThat(provider.windows.single().host).isEqualTo("activity")
    }

    @Test
    fun viewModel_isRunningUntilTheBackendAnswers() {
        val hold = CompletableDeferred<Unit>().also { auth.hold = it }
        auth.answer = Result.Error(DataError.NoConnection)
        val viewModel = SignInViewModel(provider, auth)
        viewModel.tap(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value.running).isEqualTo(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value.hasFailed).isFalse()
        hold.complete(Unit)
        assertThat(viewModel.state.value.running).isNull()
        assertThat(viewModel.state.value.hasFailed).isTrue()
    }

    @Test
    fun viewModel_runsOneSignInAtATime() {
        val hold = CompletableDeferred<Unit>().also { provider.hold = it }
        val viewModel = SignInViewModel(provider, auth)
        viewModel.tap(SignInProvider.GOOGLE)
        viewModel.tap(SignInProvider.GOOGLE)
        viewModel.tap(SignInProvider.APPLE)
        assertThat(viewModel.state.value).isEqualTo(SignInState(running = SignInProvider.GOOGLE))
        hold.complete(Unit)
        assertThat(provider.asked).containsExactly(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value).isEqualTo(SignInState())
    }

    @Test
    fun viewModel_showsAFailureUntilTheNextTry() {
        val viewModel = SignInViewModel(provider, auth)
        provider.result = ProviderResult.Failed
        viewModel.tap(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value).isEqualTo(SignInState(hasFailed = true))
        provider.hold = CompletableDeferred()
        viewModel.tap(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value).isEqualTo(SignInState(running = SignInProvider.GOOGLE))
    }

    @Test
    fun viewModel_showsAFailureOfTheBackend() {
        auth.answer = Result.Error(DataError.SignInRejected)
        val viewModel = SignInViewModel(provider, auth)
        viewModel.tap(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value).isEqualTo(SignInState(hasFailed = true))
    }

    @Test
    fun viewModel_saysNothingAfterACancelledSignIn() {
        provider.result = ProviderResult.Cancelled
        val viewModel = SignInViewModel(provider, auth)
        viewModel.tap(SignInProvider.GOOGLE)
        assertThat(viewModel.state.value).isEqualTo(SignInState())
        assertThat(auth.tokens).isEmpty()
    }
}
