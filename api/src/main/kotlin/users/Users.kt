package dev.akif.shoppinglist.api.users

import dev.akif.shoppinglist.api.apiPath
import dev.akif.shoppinglist.api.errorBody
import dev.akif.shoppinglist.api.page
import dev.akif.shoppinglist.api.perPage
import dev.akif.tapik.API
import dev.akif.tapik.PathVariable
import dev.akif.tapik.Status
import dev.akif.tapik.URIWithParameters0
import dev.akif.tapik.ValueClass
import dev.akif.tapik.codec.StringCodecs
import dev.akif.tapik.div
import dev.akif.tapik.jackson.jsonBody
import dev.akif.tapik.output
import dev.akif.tapik.path
import dev.akif.tapik.plus

@JvmInline value class UserId(
    override val value: Long,
) : ValueClass<Long>

data class UserResponse(
    val id: UserId,
    val firstName: String,
    val lastName: String?,
)

object Users : API {
    val base: URIWithParameters0 = apiPath / "users"

    val userId: PathVariable<UserId> = path(name = "userId", codec = StringCodecs.ofValueClass())

    val listUsers by endpoint(
        description = "List all users",
        details = "Returns the list of all users in the system.",
    ) {
        get(base + page + perPage)
            .output { jsonBody<List<UserResponse>>(name = "users") }
    }

    val getUser by endpoint(
        description = "Get a user",
        details = "Returns the user with given id.",
    ) {
        get(base / userId)
            .output { jsonBody<UserResponse>(name = "user") }
            .output(Status.NotFound) { errorBody(name = "userNotFound") }
    }
}
