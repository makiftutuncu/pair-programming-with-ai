package dev.akif.shoppinglist.analytics

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI

@ConfigurationProperties("shopping-list")
data class ShoppingListProperties(
    val url: URI,
)
