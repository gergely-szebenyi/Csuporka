package com.prekogdevs.csuporka.contract.profile

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import com.prekogdevs.csuporka.contract.json.ContractJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.SerializationException

class ProfileDtoTest {
    private val full = ProfileDto(name = "Teszt Elek", email = "teszt.elek@example.com", provider = AuthProvider.GOOGLE)
    private val fullJson = """{"name":"Teszt Elek","email":"teszt.elek@example.com","provider":"GOOGLE"}"""

    private val unknown = ProfileDto(name = null, email = null, provider = AuthProvider.APPLE)
    private val unknownJson = """{"name":null,"email":null,"provider":"APPLE"}"""

    private fun read(text: String) = ContractJson.decodeFromString(ProfileDto.serializer(), text)

    @Test
    fun profileIsWrittenExactly() {
        assertEquals(fullJson, ContractJson.encodeToString(ProfileDto.serializer(), full))
        assertEquals(unknownJson, ContractJson.encodeToString(ProfileDto.serializer(), unknown))
    }

    @Test
    fun profileIsReadBack() {
        val read = read(fullJson)
        assertEquals(full, read)
        assertEquals("Teszt Elek", read.name)
        assertEquals("teszt.elek@example.com", read.email)
        assertEquals(AuthProvider.GOOGLE, read.provider)
        assertEquals(unknown, read(unknownJson))
    }

    @Test
    fun missingNameFails() {
        assertFailsWith<SerializationException> { read("""{"email":null,"provider":"APPLE"}""") }
    }
}
