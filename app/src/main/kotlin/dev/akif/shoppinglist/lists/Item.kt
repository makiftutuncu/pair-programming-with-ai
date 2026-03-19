package dev.akif.shoppinglist.lists

import dev.akif.shoppinglist.api.lists.ItemId
import dev.akif.shoppinglist.api.lists.ItemResponse
import kotlin.time.Instant

data class Item(
    val id: ItemId,
    val name: String,
    val checked: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

fun Item.toResponse(): ItemResponse =
    ItemResponse(
        id = id,
        name = name,
        checked = checked,
    )
