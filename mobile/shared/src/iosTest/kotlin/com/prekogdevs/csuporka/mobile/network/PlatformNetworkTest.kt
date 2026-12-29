package com.prekogdevs.csuporka.mobile.network

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorCannotConnectToHost
import platform.Foundation.NSURLErrorCannotFindHost
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNetworkConnectionLost
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorSecureConnectionFailed
import platform.Foundation.NSURLErrorTimedOut
import kotlin.test.Test

class PlatformNetworkTest {

    private fun failure(code: Long, domain: String? = NSURLErrorDomain) =
        DarwinHttpRequestException(NSError.errorWithDomain(domain, code, userInfo = null))

    @Test
    fun timedOutIsATimeout() {
        assertThat(failure(NSURLErrorTimedOut).toDataError()).isEqualTo(DataError.Timeout)
    }

    @Test
    fun otherNetworkFailuresAreNoConnection() {
        val codes = listOf(
            NSURLErrorNotConnectedToInternet,
            NSURLErrorCannotFindHost,
            NSURLErrorCannotConnectToHost,
            NSURLErrorNetworkConnectionLost,
            NSURLErrorSecureConnectionFailed,
        )
        for (code in codes) {
            assertThat(failure(code).toDataError(), name = "$code").isEqualTo(DataError.NoConnection)
        }
    }

    @Test
    fun errorOfAnotherDomainIsUnexpected() {
        assertThat(failure(1, domain = "other").toDataError()).isEqualTo(DataError.Unexpected)
    }
}
