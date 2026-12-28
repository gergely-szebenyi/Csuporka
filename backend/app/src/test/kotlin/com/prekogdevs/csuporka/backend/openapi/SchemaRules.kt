package com.prekogdevs.csuporka.backend.openapi

import tools.jackson.databind.JsonNode

/**
 * The strict schema rules of `backend/AGENTS.md` §4, checked over a whole OpenAPI document. Returns
 * one message per violation, each with the JSON path where it was found, so a failing test names
 * every problem at once.
 */
object SchemaRules {

    const val CODES_EXTENSION = "x-error-codes"
    private const val PROBLEM_REF = "#/components/schemas/Problem"
    private const val PROBLEM_MEDIA_TYPE = "application/problem+json"
    private val COMPOSITIONS = listOf("oneOf", "anyOf")
    private val HTTP_METHODS = setOf("get", "put", "post", "delete", "options", "head", "patch", "trace")

    fun violations(document: JsonNode): List<String> = buildList {
        document["components"]?.get("schemas")?.properties()?.forEach { [name, schema] ->
            checkSchema(schema, "components.schemas.$name", this)
        }
        document["paths"]?.properties()?.forEach { [path, item] ->
            item.properties().filter { [method, _] -> method in HTTP_METHODS }.forEach { [method, operation] ->
                checkOperation(operation, "$method $path", this)
            }
        }
    }

    private fun checkOperation(operation: JsonNode, where: String, out: MutableList<String>) {
        operation["parameters"]?.values()?.forEachIndexed { index, parameter ->
            checkSchema(parameter["schema"], "$where parameters[$index]", out)
        }
        operation["requestBody"]?.get("content")?.properties()?.forEach { [type, media] ->
            checkSchema(media["schema"], "$where requestBody $type", out)
        }
        val responses = operation["responses"]
        val statuses = responses?.propertyNames()?.toList().orEmpty()
        if (statuses.none { it.startsWith("2") }) out += "$where: no success response"
        if ("500" !in statuses) out += "$where: no 500 response"
        statuses.forEach { status ->
            val response = responses!![status]
            if (status.startsWith("4") || status.startsWith("5")) {
                checkErrorResponse(response, "$where $status", out)
            } else {
                response["content"]?.properties()?.forEach { [type, media] ->
                    checkSchema(media["schema"], "$where $status $type", out)
                }
            }
        }
    }

    private fun checkErrorResponse(response: JsonNode, where: String, out: MutableList<String>) {
        val content = response["content"]
        if (content == null || content.propertyNames().toList() != listOf(PROBLEM_MEDIA_TYPE)) {
            out += "$where: error response is not only $PROBLEM_MEDIA_TYPE"
        } else if (content[PROBLEM_MEDIA_TYPE]["schema"]?.get($$"$ref")?.asString() != PROBLEM_REF) {
            out += "$where: error response is not the Problem schema"
        }
        if (response[CODES_EXTENSION]?.isEmpty != false) out += "$where: error response names no error code"
    }

    private fun checkSchema(schema: JsonNode?, where: String, out: MutableList<String>) {
        if (schema == null) {
            out += "$where: missing schema"
            return
        }
        if (schema.has($$"$ref")) return
        val composition = COMPOSITIONS.firstOrNull { schema.has(it) }
        if (composition != null) {
            if (!schema.has("discriminator")) out += "$where: $composition without a discriminator"
            schema[composition].values().forEachIndexed { i, part -> checkSchema(part, "$where.$composition[$i]", out) }
            return
        }
        if (schema.has("allOf")) {
            schema["allOf"].values().forEachIndexed { i, part -> checkSchema(part, "$where.allOf[$i]", out) }
            return
        }
        val types = schema["type"]?.let { type -> if (type.isArray) type.values().map { it.asString() } else listOf(type.asString()) }
        if (types.isNullOrEmpty()) {
            out += "$where: no type"
            return
        }
        val additional = schema["additionalProperties"]
        if (additional != null && additional.isBoolean && additional.asBoolean()) {
            out += "$where: allows arbitrary extra properties"
        }
        if ("object" in types) {
            val properties = schema["properties"]
            when {
                properties != null -> {
                    val required = schema["required"]?.values()?.map { it.asString() }.orEmpty().toSet()
                    val missing = properties.propertyNames().filterNot { it in required }
                    if (missing.isNotEmpty()) out += "$where: properties not required: $missing"
                    properties.properties().forEach { [name, property] -> checkSchema(property, "$where.$name", out) }
                }
                additional != null && additional.isObject -> checkSchema(additional, "$where.additionalProperties", out)
                else -> out += "$where: free-form object"
            }
        }
        if ("array" in types) checkSchema(schema["items"], "$where.items", out)
    }
}
