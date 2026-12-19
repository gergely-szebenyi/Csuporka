package com.prekogdevs.csuporka.contract.json

import kotlinx.serialization.json.Json

/**
 * The JSON configuration of the Csuporka API. The app reads and writes every request and response
 * body with it, unchanged.
 *
 * Every setting is written out, even where it equals the library's default, so that a library
 * update cannot change the wire format silently.
 */
public val ContractJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = true
    encodeDefaults = true
    coerceInputValues = false
    isLenient = false
    prettyPrint = false
}
