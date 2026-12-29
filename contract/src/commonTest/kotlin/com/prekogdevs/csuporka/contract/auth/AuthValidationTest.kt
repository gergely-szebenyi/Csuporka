package com.prekogdevs.csuporka.contract.auth

import com.prekogdevs.csuporka.contract.error.FieldErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthValidationTest {
    private fun required(field: String) = FieldErrorDto(field = field, code = FieldErrorCode.REQUIRED, min = null, max = null)

    private fun signIn(idToken: String, nonce: String, name: String? = null) =
        SignInRequestDto(provider = AuthProvider.GOOGLE, idToken = idToken, nonce = nonce, name = name)

    @Test
    fun validSignInHasNoErrors() {
        assertEquals(emptyList(), validateSignIn(signIn("id-token", "abc")))
    }

    @Test
    fun emptyIdTokenAndNonceAreRequiredInFieldOrder() {
        assertEquals(listOf(required("idToken"), required("nonce")), validateSignIn(signIn("", "")))
    }

    @Test
    fun whitespaceOnlyNonceIsRequired() {
        assertEquals(listOf(required("nonce")), validateSignIn(signIn("id-token", " \t\n")))
    }

    @Test
    fun noBreakSpaceOnlyIdTokenIsRequired() {
        assertEquals(listOf(required("idToken")), validateSignIn(signIn("  ", "abc")))
    }

    @Test
    fun veryLongIdTokenPasses() {
        assertEquals(emptyList(), validateSignIn(signIn("a".repeat(10000), "abc")))
    }

    @Test
    fun anyNamePasses() {
        listOf(null, "", "a".repeat(1000)).forEach { name ->
            assertEquals(emptyList(), validateSignIn(signIn("id-token", "abc", name)))
        }
    }

    @Test
    fun validRefreshHasNoErrors() {
        assertEquals(emptyList(), validateRefresh(RefreshRequestDto(refreshToken = "refresh-1")))
    }

    @Test
    fun spacesOnlyRefreshTokenIsRequired() {
        assertEquals(listOf(required("refreshToken")), validateRefresh(RefreshRequestDto(refreshToken = "   ")))
    }

    @Test
    fun emptyRefreshTokenIsRequired() {
        assertEquals(listOf(required("refreshToken")), validateRefresh(RefreshRequestDto(refreshToken = "")))
    }

    @Test
    fun noBreakSpaceOnlyRefreshTokenIsRequired() {
        assertEquals(listOf(required("refreshToken")), validateRefresh(RefreshRequestDto(refreshToken = " ")))
    }
}
