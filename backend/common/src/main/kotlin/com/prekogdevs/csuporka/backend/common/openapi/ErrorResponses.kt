package com.prekogdevs.csuporka.backend.common.openapi

import com.prekogdevs.csuporka.backend.common.error.ErrorCatalog
import com.prekogdevs.csuporka.contract.error.ErrorCode
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.responses.ApiResponses

/** Writes error responses into an operation: one per status, each the contract's problem body. */
internal object ErrorResponses {

    const val PROBLEM_SCHEMA = "Problem"
    const val PROBLEM_MEDIA_TYPE = "application/problem+json"

    /** The extension listing the error codes of one response; the description repeats them. */
    const val CODES_EXTENSION = "x-error-codes"

    fun add(operation: Operation, codes: Collection<ErrorCode>) {
        val responses = operation.responses ?: ApiResponses().also { operation.responses = it }
        codes.groupBy { ErrorCatalog.entry(it).status.value() }.forEach { (status, statusCodes) ->
            val key = status.toString()
            val merged = (codesOf(responses[key]) + statusCodes.map { it.name }).distinct().sorted()
            responses.addApiResponse(key, problemResponse(merged))
        }
    }

    private fun codesOf(response: ApiResponse?): List<String> {
        val codes = response?.extensions?.get(CODES_EXTENSION) as? List<*> ?: return emptyList()
        return codes.map { it.toString() }
    }

    private fun problemResponse(codes: List<String>): ApiResponse = ApiResponse()
        .description("Error codes: ${codes.joinToString()}")
        .content(
            Content().addMediaType(
                PROBLEM_MEDIA_TYPE,
                MediaType().schema(Schema<Any>().`$ref`("#/components/schemas/$PROBLEM_SCHEMA")),
            ),
        )
        .also { it.addExtension(CODES_EXTENSION, codes) }
}
