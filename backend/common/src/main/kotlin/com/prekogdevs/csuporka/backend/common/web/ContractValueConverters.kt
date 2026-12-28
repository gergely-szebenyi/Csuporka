package com.prekogdevs.csuporka.backend.common.web

import com.prekogdevs.csuporka.contract.json.ContractJson
import com.prekogdevs.csuporka.contract.json.LocalDateSerializer
import com.prekogdevs.csuporka.contract.json.UuidSerializer
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.JsonPrimitive
import org.springframework.core.convert.converter.Converter
import org.springframework.stereotype.Component

/**
 * Reads a UUID path variable or query parameter as the contract reads it in a body: canonical
 * form, any letter case. A malformed value fails the conversion.
 */
@Component
class UuidConverter : Converter<String, Uuid> {
    override fun convert(source: String): Uuid = ContractJson.decodeFromJsonElement(UuidSerializer, JsonPrimitive(source))
}

/** Reads a calendar-day query parameter as the contract reads it in a body: only `YYYY-MM-DD`. */
@Component
class LocalDateConverter : Converter<String, LocalDate> {
    override fun convert(source: String): LocalDate =
        ContractJson.decodeFromJsonElement(LocalDateSerializer, JsonPrimitive(source))
}
