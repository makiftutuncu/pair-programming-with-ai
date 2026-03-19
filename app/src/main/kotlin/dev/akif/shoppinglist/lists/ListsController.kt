package dev.akif.shoppinglist.lists

import dev.akif.shoppinglist.api.APIError
import dev.akif.shoppinglist.api.lists.*
import dev.akif.shoppinglist.api.lists.generated.ListsEndpoints.*
import dev.akif.shoppinglist.api.lists.generated.ListsServer
import dev.akif.shoppinglist.api.users.UserId
import dev.akif.shoppinglist.users.UsersService
import org.springframework.web.bind.annotation.RestController

@RestController
class ListsController(
    private val users: UsersService,
    private val lists: ListsService,
) : ListsServer {
    override fun addItemToShoppingList(
        userId: UserId,
        request: AddItemRequest,
    ): AddItemToShoppingList.Response =
        lists.addItemToShoppingList(userId, request).fold(
            {
                when (it) {
                    ListsService.AddItemError.InvalidItem -> {
                        AddItemToShoppingList.Response.BadRequest(
                            APIError(message = "Item is invalid", details = request.name),
                        )
                    }

                    ListsService.AddItemError.UserNotFound -> {
                        AddItemToShoppingList.Response.NotFound(
                            APIError(message = "User is not found", details = "$userId"),
                        )
                    }

                    ListsService.AddItemError.AlreadyExists -> {
                        AddItemToShoppingList.Response.Conflict(
                            APIError(message = "Item already exists", details = request.name),
                        )
                    }
                }
            },
        ) { list ->
            AddItemToShoppingList.Response.Created(
                shoppingList = list.map { it.toResponse() },
                location = GetShoppingList.uri(userId),
            )
        }

    override fun deleteShoppingListItem(
        userId: UserId,
        itemId: ItemId,
    ): DeleteShoppingListItem.Response =
        when (lists.deleteShoppingListItem(userId, itemId)) {
            null -> {
                DeleteShoppingListItem.Response.NoContent
            }

            ListsService.DeleteItemError.UserNotFound -> {
                DeleteShoppingListItem.Response.NotFoundItemNotFound(
                    APIError(message = "User is not found", details = "$userId"),
                )
            }

            ListsService.DeleteItemError.ItemNotFound -> {
                DeleteShoppingListItem.Response.NotFoundItemNotFound(
                    APIError(message = "Item is not found", details = "$itemId"),
                )
            }
        }

    override fun getShoppingList(userId: UserId): GetShoppingList.Response =
        when (val user = users.getUser(userId)) {
            null -> GetShoppingList.Response.NotFound(APIError(message = "User is not found", details = "$userId"))
            else -> GetShoppingList.Response.Ok(user.list.map { it.toResponse() })
        }

    override fun updateShoppingListItem(
        userId: UserId,
        itemId: ItemId,
        request: UpdateItemRequest,
    ): UpdateShoppingListItem.Response =
        lists.updateShoppingListItem(userId, itemId, request).fold({
            when (it) {
                ListsService.UpdateItemError.ItemNotFound -> {
                    UpdateShoppingListItem.Response.NotFoundItemNotFound(
                        APIError(message = "Item is not found", details = "$itemId"),
                    )
                }

                ListsService.UpdateItemError.UserNotFound -> {
                    UpdateShoppingListItem.Response.NotFoundUserNotFound(
                        APIError(message = "User is not found", details = "$userId"),
                    )
                }

                ListsService.UpdateItemError.AlreadyExists -> {
                    UpdateShoppingListItem.Response.Conflict(
                        APIError(message = "Item already exists", details = "${request.name}"),
                    )
                }
            }
        }) { list ->
            UpdateShoppingListItem.Response.Ok(list.map { it.toResponse() })
        }
}
