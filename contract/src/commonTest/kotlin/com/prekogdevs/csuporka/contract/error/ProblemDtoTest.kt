package com.prekogdevs.csuporka.contract.error

import com.prekogdevs.csuporka.contract.json.ContractJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.SerializationException

class ProblemDtoTest {
    private val validation = ProblemDto(
        status = 400,
        code = ErrorCode.VALIDATION_FAILED,
        title = "Validation failed",
        detail = "The request breaks a field rule.",
        fieldErrors = listOf(
            FieldErrorDto(field = "name", code = FieldErrorCode.TOO_LONG, min = null, max = 100),
            FieldErrorDto(field = "ingredients[2].name", code = FieldErrorCode.REQUIRED, min = null, max = null),
        ),
    )
    private val validationJson =
        """{"status":400,"code":"VALIDATION_FAILED","title":"Validation failed",""" +
            """"detail":"The request breaks a field rule.","fieldErrors":[""" +
            """{"field":"name","code":"TOO_LONG","min":null,"max":100},""" +
            """{"field":"ingredients[2].name","code":"REQUIRED","min":null,"max":null}]}"""

    private val notFound = ProblemDto(
        status = 404,
        code = ErrorCode.NOT_FOUND,
        title = "Not found",
        detail = "The item does not exist.",
        fieldErrors = emptyList(),
    )
    private val notFoundJson =
        """{"status":404,"code":"NOT_FOUND","title":"Not found","detail":"The item does not exist.","fieldErrors":[]}"""

    private fun write(value: ProblemDto) = ContractJson.encodeToString(ProblemDto.serializer(), value)
    private fun read(text: String) = ContractJson.decodeFromString(ProblemDto.serializer(), text)

    @Test
    fun validationProblemIsWrittenExactly() {
        assertEquals(validationJson, write(validation))
    }

    @Test
    fun validationProblemIsReadBack() {
        val read = read(validationJson)
        assertEquals(validation, read)
        assertEquals(400, read.status)
        assertEquals(ErrorCode.VALIDATION_FAILED, read.code)
        assertEquals("Validation failed", read.title)
        assertEquals("The request breaks a field rule.", read.detail)
        assertEquals(listOf("name", "ingredients[2].name"), read.fieldErrors.map { it.field })
        assertEquals(listOf(100, null), read.fieldErrors.map { it.max })
    }

    @Test
    fun problemWithoutFieldErrorsIsWrittenExactly() {
        assertEquals(notFoundJson, write(notFound))
    }

    @Test
    fun problemWithoutFieldErrorsIsReadBack() {
        assertEquals(notFound, read(notFoundJson))
    }

    @Test
    fun standardProblemFieldsAreSkipped() {
        val withStandardFields =
            """{"type":"about:blank","title":"Not found","status":404,"detail":"The item does not exist.",""" +
                """"instance":"/api/recipes/1","code":"NOT_FOUND","fieldErrors":[]}"""
        val value = read(withStandardFields)
        assertEquals(notFound, value)
        assertEquals(notFoundJson, write(value))
    }

    @Test
    fun lowerLimitIsReadBack() {
        val json = """{"field":"name","code":"TOO_SHORT","min":3,"max":null}"""
        val read = ContractJson.decodeFromString(FieldErrorDto.serializer(), json)
        assertEquals(FieldErrorCode.TOO_SHORT, read.code)
        assertEquals(3, read.min)
        assertEquals(null, read.max)
    }

    @Test
    fun missingFieldErrorsFails() {
        assertFailsWith<SerializationException> {
            read("""{"status":404,"code":"NOT_FOUND","title":"Not found","detail":"The item does not exist."}""")
        }
    }

    @Test
    fun nullCodeFails() {
        assertFailsWith<SerializationException> {
            read("""{"status":404,"code":null,"title":"Not found","detail":"x","fieldErrors":[]}""")
        }
    }

    @Test
    fun unknownCodeFails() {
        assertFailsWith<SerializationException> {
            read("""{"status":418,"code":"TEAPOT","title":"Teapot","detail":"x","fieldErrors":[]}""")
        }
    }

    @Test
    fun fieldErrorWithoutLimitsFails() {
        assertFailsWith<SerializationException> {
            read(
                """{"status":400,"code":"VALIDATION_FAILED","title":"t","detail":"d",""" +
                    """"fieldErrors":[{"field":"name","code":"REQUIRED"}]}""",
            )
        }
    }
}
