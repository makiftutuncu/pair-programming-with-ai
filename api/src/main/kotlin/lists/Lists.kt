package dev.akif.shoppinglist.api.lists

import dev.akif.shoppinglist.api.errorBody
import dev.akif.shoppinglist.api.users.UserId
import dev.akif.shoppinglist.api.users.Users
import dev.akif.tapik.API
import dev.akif.tapik.EmptyBody
import dev.akif.tapik.Header
import dev.akif.tapik.PathVariable
import dev.akif.tapik.Status
import dev.akif.tapik.URIWithParameters1
import dev.akif.tapik.ValueClass
import dev.akif.tapik.codec.StringCodecs
import dev.akif.tapik.div
import dev.akif.tapik.headersOf
import dev.akif.tapik.input
import dev.akif.tapik.jackson.jsonBody
import dev.akif.tapik.output
import dev.akif.tapik.path

@JvmInline value class ItemId(
    override val value: Long,
) : ValueClass<Long>

data class ItemResponse(
    val id: ItemId,
    val name: String,
    val checked: Boolean,
)

data class AddItemRequest(
    val name: String,
)

data class UpdateItemRequest(
    val name: String?,
    val checked: Boolean?,
)

object Lists : API {
    val base: URIWithParameters1<UserId> = Users.base / Users.userId / "shopping-list"

    val itemId: PathVariable<ItemId> = path(name = "itemId", codec = StringCodecs.ofValueClass())

    val getShoppingList by endpoint(
        description = "Get the shopping list of user",
        details = "Returns the shopping list of the user with given id.",
    ) {
        get(base)
            .output { jsonBody<List<ItemResponse>>(name = "shoppingList") }
            .output(Status.NotFound) { errorBody(name = "userNotFound") }
    }

    val addItemToShoppingList by endpoint(
        description = "Add an item to shopping list",
        details = "Adds given item to the shopping list of the user with given id.",
    ) {
        post(base)
            .input { jsonBody<AddItemRequest>(name = "request") }
            .output(Status.Created, headersOf(Header.Location)) {
                jsonBody<List<ItemResponse>>(name = "shoppingList")
            }.output(Status.BadRequest) { errorBody(name = "invalidItem") }
            .output(Status.Conflict) { errorBody(name = "alreadyExists") }
            .output(Status.NotFound) { errorBody(name = "userNotFound") }
    }

    val updateShoppingListItem by endpoint(
        description = "Update an item in the shopping list",
        details = "Updates the item with given id in the shopping list of the user with given id.",
    ) {
        patch(base / itemId)
            .input { jsonBody<UpdateItemRequest>(name = "request") }
            .output { jsonBody<List<ItemResponse>>(name = "shoppingList") }
            .output(Status.NotFound) { errorBody(name = "userNotFound") }
            .output(Status.NotFound) { errorBody(name = "itemNotFound") }
            .output(Status.Conflict) { errorBody(name = "alreadyExists") }
    }

    val deleteShoppingListItem by endpoint(
        description = "Deletes an item from the shopping list",
        details = "Deletes the item with given id from the shopping list of the user with given id.",
    ) {
        delete(base / itemId)
            .output(Status.NoContent) { EmptyBody }
            .output(Status.NotFound) { errorBody(name = "userNotFound") }
            .output(Status.NotFound) { errorBody(name = "itemNotFound") }
    }
}
