package dev.akif.shoppinglist.analytics

import dev.akif.shoppinglist.api.lists.generated.ListsEndpoints
import dev.akif.shoppinglist.api.users.generated.UsersEndpoints
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class AnalyticsController(
    private val client: ShoppingListClient,
) {
    @GetMapping("/api/v1/top-items")
    fun getTopItems(
        @RequestParam(name = "number", required = false, defaultValue = "5") number: Int,
    ): Map<String, Int> {
        val users =
            when (val response = client.listUsers(page = 1, perPage = 1000)) {
                is UsersEndpoints.ListUsers.Response.Ok -> {
                    response.users
                }
            }

        val items =
            users.flatMap { user ->
                when (val response = client.getShoppingList(user.id)) {
                    is ListsEndpoints.GetShoppingList.Response.NotFound -> emptyList()
                    is ListsEndpoints.GetShoppingList.Response.Ok -> response.shoppingList
                }
            }

        return linkedMapOf(
            *items
                .groupingBy { it.name }
                .eachCount()
                .toList()
                .sortedByDescending { it.second }
                .take(number)
                .toTypedArray(),
        )
    }
}
