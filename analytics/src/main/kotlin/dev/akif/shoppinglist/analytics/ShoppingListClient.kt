package dev.akif.shoppinglist.analytics

import dev.akif.shoppinglist.api.lists.generated.ListsEndpoints
import dev.akif.shoppinglist.api.users.generated.UsersEndpoints
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class ShoppingListClient(
    config: ShoppingListProperties,
) : UsersEndpoints.ListUsers.Client,
    ListsEndpoints.GetShoppingList.Client {
    override val restClient: RestClient = RestClient.create(config.url)
}
