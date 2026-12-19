package com.tibhukebus.app.core.network

import kotlinx.serialization.json.Json

/** The one Json configuration used for every API and auth call. */
fun appJson() = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
    coerceInputValues = true
}
