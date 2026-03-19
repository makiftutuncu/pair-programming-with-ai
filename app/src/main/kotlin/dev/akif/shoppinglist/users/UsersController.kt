package dev.akif.shoppinglist.users

import dev.akif.shoppinglist.api.APIError
import dev.akif.shoppinglist.api.users.UserId
import dev.akif.shoppinglist.api.users.generated.UsersEndpoints.GetUser
import dev.akif.shoppinglist.api.users.generated.UsersEndpoints.ListUsers
import dev.akif.shoppinglist.api.users.generated.UsersServer
import org.springframework.web.bind.annotation.RestController

@RestController
class UsersController(
    private val users: UsersService,
) : UsersServer {
    override fun getUser(userId: UserId): GetUser.Response {
        val user =
            users.getUser(userId) ?: return GetUser.Response.NotFound(
                APIError(
                    message = "User is not found",
                    details = "$userId",
                ),
            )
        return GetUser.Response.Ok(user.toResponse())
    }

    override fun listUsers(
        page: Int,
        perPage: Int,
    ): ListUsers.Response {
        val users = users.listUsers(page, perPage)
        return ListUsers.Response.Ok(users.map { it.toResponse() })
    }
}
