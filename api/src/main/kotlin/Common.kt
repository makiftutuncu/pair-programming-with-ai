package dev.akif.shoppinglist.api

import dev.akif.tapik.JsonBody
import dev.akif.tapik.QueryParameter
import dev.akif.tapik.URIWithParameters0
import dev.akif.tapik.div
import dev.akif.tapik.jackson.jsonBody
import dev.akif.tapik.query

val apiPath: URIWithParameters0 = "api" / "v1"

val page: QueryParameter<Int> = query.int(name = "page").optional(default = 1)

val perPage: QueryParameter<Int> = query.int(name = "perPage").optional(default = 5)

data class APIError(
    val message: String,
    val details: String? = null,
)

fun errorBody(name: String): JsonBody<APIError> = jsonBody<APIError>(name)
