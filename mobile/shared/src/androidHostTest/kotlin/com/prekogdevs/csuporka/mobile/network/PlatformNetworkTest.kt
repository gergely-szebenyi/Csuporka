package com.prekogdevs.csuporka.mobile.network

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import kotlin.test.Test

class PlatformNetworkTest {

    @Test
    fun socketTimeoutIsATimeout() {
        assertThat(SocketTimeoutException().toDataError()).isEqualTo(DataError.Timeout)
    }

    @Test
    fun otherNetworkFailuresAreNoConnection() {
        val failures = listOf(
            UnknownHostException(),
            ConnectException(),
            SSLHandshakeException("bad certificate"),
            IOException("unexpected end of stream"),
        )
        for (failure in failures) {
            assertThat(failure.toDataError(), name = failure.toString()).isEqualTo(DataError.NoConnection)
        }
    }
}
