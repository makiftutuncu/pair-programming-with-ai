package dev.akif.shoppinglist.users

import dev.akif.shoppinglist.api.users.UserId
import dev.akif.shoppinglist.api.users.UserResponse
import dev.akif.shoppinglist.lists.Item
import kotlin.time.Instant

data class User(
    val id: UserId,
    val firstName: String,
    val lastName: String?,
    val list: List<Item>,
    val createdAt: Instant,
    val updatedAt: Instant,
)

fun User.toResponse(): UserResponse =
    UserResponse(
        id = id,
        firstName = firstName,
        lastName = lastName,
    )
