package com.prekogdevs.csuporka.contract.auth

import com.prekogdevs.csuporka.contract.json.ContractJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.SerializationException

class AuthDtoTest {
    private val googleSignIn = SignInRequestDto(provider = AuthProvider.GOOGLE, idToken = "google-id-token", nonce = "abc", name = null)
    private val googleSignInJson = """{"provider":"GOOGLE","idToken":"google-id-token","nonce":"abc","name":null}"""

    private val appleSignIn =
        SignInRequestDto(provider = AuthProvider.APPLE, idToken = "apple-id-token", nonce = "n-1", name = "Teszt Elek")
    private val appleSignInJson = """{"provider":"APPLE","idToken":"apple-id-token","nonce":"n-1","name":"Teszt Elek"}"""

    private val refresh = RefreshRequestDto(refreshToken = "refresh-1")
    private val refreshJson = """{"refreshToken":"refresh-1"}"""

    private val tokens = TokenPairDto(accessToken = "access-2", refreshToken = "refresh-2")
    private val tokensJson = """{"accessToken":"access-2","refreshToken":"refresh-2"}"""

    private fun readSignIn(text: String) = ContractJson.decodeFromString(SignInRequestDto.serializer(), text)

    @Test
    fun googleSignInIsWrittenExactly() {
        assertEquals(googleSignInJson, ContractJson.encodeToString(SignInRequestDto.serializer(), googleSignIn))
    }

    @Test
    fun googleSignInIsReadBack() {
        assertEquals(googleSignIn, readSignIn(googleSignInJson))
    }

    @Test
    fun appleSignInIsWrittenExactly() {
        assertEquals(appleSignInJson, ContractJson.encodeToString(SignInRequestDto.serializer(), appleSignIn))
    }

    @Test
    fun appleSignInIsReadBack() {
        val read = readSignIn(appleSignInJson)
        assertEquals(appleSignIn, read)
        assertEquals(AuthProvider.APPLE, read.provider)
        assertEquals("apple-id-token", read.idToken)
        assertEquals("n-1", read.nonce)
        assertEquals("Teszt Elek", read.name)
    }

    @Test
    fun refreshRequestIsWrittenExactly() {
        assertEquals(refreshJson, ContractJson.encodeToString(RefreshRequestDto.serializer(), refresh))
    }

    @Test
    fun refreshRequestIsReadBack() {
        assertEquals(refresh, ContractJson.decodeFromString(RefreshRequestDto.serializer(), refreshJson))
    }

    @Test
    fun tokenPairIsWrittenExactly() {
        assertEquals(tokensJson, ContractJson.encodeToString(TokenPairDto.serializer(), tokens))
    }

    @Test
    fun tokenPairIsReadBack() {
        val read = ContractJson.decodeFromString(TokenPairDto.serializer(), tokensJson)
        assertEquals(tokens, read)
        assertEquals("access-2", read.accessToken)
        assertEquals("refresh-2", read.refreshToken)
    }

    @Test
    fun unknownProviderFails() {
        assertFailsWith<SerializationException> {
            readSignIn("""{"provider":"FACEBOOK","idToken":"t","nonce":"n","name":null}""")
        }
    }

    @Test
    fun providerInAnotherLetterCaseFails() {
        assertFailsWith<SerializationException> {
            readSignIn("""{"provider":"google","idToken":"t","nonce":"n","name":null}""")
        }
    }

    @Test
    fun signInWithoutNameFails() {
        assertFailsWith<SerializationException> {
            readSignIn("""{"provider":"APPLE","idToken":"t","nonce":"n"}""")
        }
    }

    @Test
    fun signInWithoutNonceFails() {
        assertFailsWith<SerializationException> {
            readSignIn("""{"provider":"GOOGLE","idToken":"t","name":null}""")
        }
    }
}
