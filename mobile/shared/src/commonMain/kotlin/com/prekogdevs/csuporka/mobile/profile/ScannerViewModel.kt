package com.prekogdevs.csuporka.mobile.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The camera sends the same code many times a second, so a failed check is not repeated at once. */
private val RetryPause = 2.seconds

internal data class ScannerState(val problem: ScanProblem? = null)

internal enum class ScanProblem {
    NOT_AN_INVITE,

    /** It looks like an invite, but the backend does not know it. */
    UNKNOWN_INVITE,

    /** The invite could not be checked. */
    CHECK_FAILED,
}

internal sealed interface ScannerAction {
    /** The camera sees a QR code with [text]; it says so again and again while it sees the code. */
    data class OnCodeRead(val text: String) : ScannerAction
}

internal sealed interface ScannerEvent {
    data class InviteFound(val code: InviteCode) : ScannerEvent
}

internal class ScannerViewModel(private val households: HouseholdRepository) : ViewModel() {

    private val _state = MutableStateFlow(ScannerState())
    val state = _state.asStateFlow()

    private val _events = Channel<ScannerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Whether a code is being checked, or one has been found. */
    private var isBusy = false
    private val unknown = mutableSetOf<InviteCode>()

    fun onAction(action: ScannerAction) {
        when (action) {
            is ScannerAction.OnCodeRead -> read(action.text)
        }
    }

    private fun read(text: String) {
        if (isBusy) return
        val code = inviteCodeOf(text)
        when (code) {
            null -> show(ScanProblem.NOT_AN_INVITE)
            in unknown -> show(ScanProblem.UNKNOWN_INVITE)
            else -> check(code)
        }
    }

    private fun check(code: InviteCode) {
        isBusy = true
        viewModelScope.launch {
            when (val result = households.getInvitedHousehold(code)) {
                is Result.Success -> _events.send(ScannerEvent.InviteFound(code))
                is Result.Error -> {
                    if (result.error == DataError.NotFound) {
                        unknown += code
                        show(ScanProblem.UNKNOWN_INVITE)
                    } else {
                        show(ScanProblem.CHECK_FAILED)
                        delay(RetryPause)
                    }
                    isBusy = false
                }
            }
        }
    }

    private fun show(problem: ScanProblem) = _state.update { it.copy(problem = problem) }
}
