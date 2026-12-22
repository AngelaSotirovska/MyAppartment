package com.example.myappartment.repositories

import com.example.myappartment.data.PostData

internal data class ListingFilters(
    val minPrice: Int?,
    val maxPrice: Int?,
    val minRooms: Int?,
    val maxRooms: Int?,
    val furnished: Boolean?,
    val petFriendly: Boolean?
)

internal object ListingLogic {
    fun filtersFromForm(
        minPrice: String, maxPrice: String, minRooms: String, maxRooms: String,
        furnished: Boolean, petFriendly: Boolean
    ) = ListingFilters(
        minPrice.toIntOrNull(), maxPrice.toIntOrNull(),
        minRooms.toIntOrNull(), maxRooms.toIntOrNull(),
        if (furnished) true else null, if (petFriendly) true else null
    )

    fun post(
        postId: String,
        userId: String,
        username: String?,
        userImage: String?,
        userContact: String?,
        postImage: () -> String,
        title: String,
        description: String,
        location: String,
        price: Int,
        rooms: Int,
        squareFootage: String,
        city: String,
        furnished: Boolean,
        petFriendly: Boolean,
        fillerWords: List<String>,
        now: () -> Long
    ): PostData {
        val searchTerms = title.split(" ", ".", ",", "?", "!", "#", ":")
            .map { it.lowercase() }
            .filter { it.isNotEmpty() and !fillerWords.contains(it) } +
            location.split(" ", ".", ",", "?", "!", "#", ":")
                .map { it.lowercase() }
                .filter { it.isNotEmpty() and !fillerWords.contains(it) }
        return PostData(
            postId, userId, username, userImage, userContact, postImage(), title,
            description, location, price, rooms, squareFootage, city, now(),
            searchTerms, furnished, petFriendly
        )
    }

    fun search(posts: List<PostData>, searchTerm: String): List<PostData> =
        posts.filter { post ->
            post.searchTerms?.any { term -> term.contains(searchTerm) } == true
        }

    fun filter(
        posts: List<PostData>,
        minPrice: Int?,
        maxPrice: Int?,
        minRooms: Int?,
        maxRooms: Int?,
        furnished: Boolean?,
        petFriendly: Boolean?
    ): List<PostData> = posts.filter { post ->
        val priceOk = (minPrice == null || (post.price != null && post.price >= minPrice)) &&
            (maxPrice == null || (post.price != null && post.price <= maxPrice))
        val roomsOk = (minRooms == null || (post.rooms != null && post.rooms >= minRooms)) &&
            (maxRooms == null || (post.rooms != null && post.rooms <= maxRooms))
        val furnishedOk = furnished == null || post.furnished == furnished
        val petOk = petFriendly == null || post.petFriendly == petFriendly

        priceOk && roomsOk && furnishedOk && petOk
    }
}
