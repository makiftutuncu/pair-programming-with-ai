package dev.akif.shoppinglist.lists

import arrow.core.Either
import arrow.core.getOrElse
import dev.akif.shoppinglist.api.lists.AddItemRequest
import dev.akif.shoppinglist.api.lists.ItemId
import dev.akif.shoppinglist.api.lists.UpdateItemRequest
import dev.akif.shoppinglist.api.users.UserId
import dev.akif.shoppinglist.users.User
import dev.akif.shoppinglist.users.UsersService
import org.springframework.stereotype.Service
import kotlin.time.Clock

@Service
class ListsService(
    private val users: UsersService,
) {
    sealed interface AddItemError {
        data object UserNotFound : AddItemError

        data object InvalidItem : AddItemError

        data object AlreadyExists : AddItemError
    }

    fun addItemToShoppingList(
        userId: UserId,
        request: AddItemRequest,
    ): Either<AddItemError, List<Item>> {
        if (request.name.isBlank()) return Either.Left(AddItemError.InvalidItem)
        val user = users.getUser(userId) ?: return Either.Left(AddItemError.UserNotFound)
        if (request.name.trim().let { name -> user.list.any { it.name == name } }) {
            return Either.Left(AddItemError.AlreadyExists)
        }
        val item =
            Item(
                id = user.nextItemId(),
                name = request.name.trim(),
                checked = false,
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now(),
            )
        val updated = users.save(user.copy(list = user.list + item))
        return Either.Right(updated.list)
    }

    sealed interface DeleteItemError {
        data object UserNotFound : DeleteItemError

        data object ItemNotFound : DeleteItemError
    }

    fun deleteShoppingListItem(
        userId: UserId,
        itemId: ItemId,
    ): DeleteItemError? {
        val user = users.getUser(userId) ?: return DeleteItemError.UserNotFound
        val newItems = user.list.filter { it.id != itemId }
        if (newItems.size != user.list.size - 1) return DeleteItemError.ItemNotFound
        users.save(user.copy(list = newItems))
        return null
    }

    sealed interface UpdateItemError {
        data object UserNotFound : UpdateItemError

        data object ItemNotFound : UpdateItemError

        data object AlreadyExists : UpdateItemError
    }

    fun updateShoppingListItem(
        userId: UserId,
        itemId: ItemId,
        request: UpdateItemRequest,
    ): Either<UpdateItemError, List<Item>> {
        val user = users.getUser(userId) ?: return Either.Left(UpdateItemError.UserNotFound)
        val item = user.list.find { it.id == itemId } ?: return Either.Left(UpdateItemError.ItemNotFound)
        val newItem =
            item.copy(
                name = request.name ?: item.name,
                checked = request.checked ?: item.checked,
                updatedAt = Clock.System.now(),
            )
        val newList = user.list.map { if (it.id == itemId) newItem else it }
        if (newList.any { it.id != itemId && it.name == newItem.name }) {
            return Either.Left(UpdateItemError.AlreadyExists)
        }
        val updated = users.save(user.copy(list = newList))
        return Either.Right(updated.list)
    }

    private fun User.nextItemId(): ItemId {
        val maxId = list.maxByOrNull { it.id.value }?.id?.value
        return ItemId((maxId ?: 0) + 1)
    }
}
