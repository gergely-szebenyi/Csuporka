package com.prekogdevs.csuporka.backend.common.openapi

import com.prekogdevs.csuporka.backend.common.security.PublicApiPaths
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.error.ProblemDto
import io.swagger.v3.core.converter.ModelConverters
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.media.StringSchema
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springdoc.core.customizers.OperationCustomizer
import org.springdoc.core.customizers.ParameterCustomizer
import org.springdoc.core.utils.SpringDocUtils
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam

/**
 * Shapes the OpenAPI schema to the rules of `backend/AGENTS.md` §4: the contract's value types as
 * strings with their wire formats, every property required, and every error response documented as
 * the contract's problem body.
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    init {
        val config = SpringDocUtils.getConfig()
        VALUE_TYPES.forEach { [type, schema] -> config.replaceWithSchema(type, schema()) }
    }

    /** Path variables and query parameters of a contract value type get the same string schema. */
    @Bean
    fun valueTypeParameterCustomizer(): ParameterCustomizer = ParameterCustomizer { parameter, methodParameter ->
        VALUE_TYPES[methodParameter.parameterType]?.let { parameter?.schema = it() }
        parameter
    }

    /** The error responses that depend only on the endpoint's own declaration and parameters. */
    @Bean
    fun errorResponsesCustomizer(): OperationCustomizer = OperationCustomizer { operation, handlerMethod ->
        val parameters = handlerMethod.methodParameters
        val hasBody = parameters.any { it.hasParameterAnnotation(RequestBody::class.java) }
        val hasInput = hasBody || parameters.any {
            it.hasParameterAnnotation(PathVariable::class.java) || it.hasParameterAnnotation(RequestParam::class.java)
        }
        val codes = buildList {
            add(ErrorCode.INTERNAL_ERROR)
            if (hasInput) add(ErrorCode.MALFORMED_REQUEST)
            if (hasBody) add(ErrorCode.UNSUPPORTED_MEDIA_TYPE)
            handlerMethod.getMethodAnnotation(ApiErrors::class.java)?.let { addAll(it.codes) }
        }
        ErrorResponses.add(operation, codes)
        operation
    }

    /** 401 on protected endpoints, the problem schema, and every property required. */
    @Bean
    fun problemSchemaCustomizer(): OpenApiCustomizer = OpenApiCustomizer { openApi ->
        openApi.paths.orEmpty().forEach { [path, item] ->
            if (PublicApiPaths.isProtected(path)) {
                item.readOperations().forEach { ErrorResponses.add(it, listOf(ErrorCode.UNAUTHENTICATED)) }
            }
        }
        // The OpenAPI 3.1 converters, the instance springdoc itself resolves types with.
        val problemSchemas = ModelConverters.getInstance(true).readAll(ProblemDto::class.java)
        val components = openApi.components
        problemSchemas.forEach { [name, schema] ->
            val target = if (name == ProblemDto::class.simpleName) ErrorResponses.PROBLEM_SCHEMA else name
            components.addSchemas(target, schema)
        }
        components.schemas.orEmpty().values.forEach(::requireEveryProperty)
    }

    /** Every documented field is always present (`api-conventions`), nullable ones included. */
    private fun requireEveryProperty(schema: Schema<*>) {
        val properties = schema.properties ?: return
        schema.required = properties.keys.toList()
    }

    private companion object {
        const val TIME_OF_DAY_PATTERN = "^([01][0-9]|2[0-3]):[0-5][0-9]$"

        /** The contract's value types and their wire forms (`api-conventions`). */
        val VALUE_TYPES: Map<Class<*>, () -> Schema<*>> = mapOf(
            Uuid::class.java to { StringSchema().format("uuid") },
            Instant::class.java to { StringSchema().format("date-time") },
            LocalDate::class.java to { StringSchema().format("date") },
            LocalTime::class.java to { StringSchema().pattern(TIME_OF_DAY_PATTERN) },
        )
    }
}
