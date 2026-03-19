package dev.akif.shoppinglist.users

import dev.akif.shoppinglist.api.users.UserId
import org.springframework.stereotype.Service
import kotlin.time.Clock

@Service
class UsersService {
    private val db: MutableMap<UserId, User> =
        listOf(
            User(
                id = UserId(1L),
                firstName = "Mehmet Akif",
                lastName = "Tütüncü",
                list = emptyList(),
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now(),
            ),
            User(
                id = UserId(2L),
                firstName = "Test",
                lastName = null,
                list = emptyList(),
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now(),
            ),
        ).associateBy { it.id }.toMutableMap()

    fun getUser(id: UserId): User? = db[id]

    fun listUsers(
        page: Int,
        perPage: Int,
    ): List<User> =
        db.values
            .sortedBy { it.id.value }
            .drop(perPage * (page - 1))
            .take(perPage)

    fun save(user: User): User {
        val updated = user.copy(updatedAt = Clock.System.now())
        db[user.id] = updated
        return updated
    }
}
