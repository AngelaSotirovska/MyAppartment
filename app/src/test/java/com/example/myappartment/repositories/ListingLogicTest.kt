package com.example.myappartment.repositories

import com.example.myappartment.data.PostData
import org.junit.Assert.assertEquals
import org.junit.Test

class ListingLogicTest {
    private val filler = listOf("the", "be", "to", "is", "of", "and", "or", "a", "in", "it")

    @Test
    fun postMappingPreservesFieldsAndBuildsOrderedSearchTerms() {
        val post = ListingLogic.post(
            "post-id", "user-id", " owner ", "avatar", "phone", { "image" },
            " The Flat, FLAT! A#Loft:be?x.y\tz ", " description ",
            "IN Skopje,flat.. North-Side", -5, 0, " 42 m² ", " Skopje ",
            true, false, filler
        ) { 1234L }

        assertEquals(
            PostData(
                "post-id", "user-id", " owner ", "avatar", "phone", "image",
                " The Flat, FLAT! A#Loft:be?x.y\tz ", " description ",
                "IN Skopje,flat.. North-Side", -5, 0, " 42 m² ", " Skopje ",
                1234L, listOf("flat", "flat", "loft", "x", "y\tz", "skopje", "flat", "north-side"),
                true, false
            ),
            post
        )
        assertEquals(
            mapOf(
                "postId" to "post-id", "userId" to "user-id", "username" to " owner ",
                "userImage" to "avatar", "userContact" to "phone", "postImage" to "image",
                "title" to " The Flat, FLAT! A#Loft:be?x.y\tz ", "description" to " description ",
                "location" to "IN Skopje,flat.. North-Side", "price" to -5, "rooms" to 0,
                "squareFootage" to " 42 m² ", "city" to " Skopje ", "time" to 1234L,
                "searchTerms" to listOf("flat", "flat", "loft", "x", "y\tz", "skopje", "flat", "north-side"),
                "furnished" to true, "petFriendly" to false
            ),
            post.toMap()
        )
    }

    @Test
    fun editMappingRetainsNullableMetadataAndStringifiedNullImage() {
        val post = ListingLogic.post(
            "existing", "current-user", null, null, null, { null.toString() },
            "", "", "", 7, 2, "", "", false, true, filler
        ) { 0L }
        assertEquals(
            PostData("existing", "current-user", null, null, null, "null", "", "", "",
                7, 2, "", "", 0L, emptyList(), false, true),
            post
        )
        assertEquals("null", post.toMap()["postImage"])
    }

    @Test
    fun termsUseProvidedFillerAndOnlySpecifiedDelimiters() {
        val post = ListingLogic.post(
            "p", "u", null, null, null, { "" }, "The/and\nIt", "",
            "The and THE", 0, 0, "", "", false, false, listOf("the")
        ) { 1L }
        assertEquals(listOf("the/and\nit", "and"), post.searchTerms)
    }

    @Test
    fun mappingBuildsTermsBeforeImageAndTimestamp() {
        val events = mutableListOf<String>()
        val observedFiller = object : AbstractList<String>() {
            override val size = 0
            override fun get(index: Int): String = throw IndexOutOfBoundsException()
            override fun contains(element: String): Boolean {
                events.add("term:$element")
                return false
            }
        }
        ListingLogic.post(
            "p", "u", null, null, null, { events.add("image"); "url" },
            "Title", "", "Place", 1, 1, "", "", false, false, observedFiller
        ) { events.add("time"); 1L }
        assertEquals(listOf("term:title", "term:place", "image", "time"), events)
    }

    @Test
    fun searchMatchesCaseSensitiveSubstringsInTermsAndKeepsOrder() {
        val first = PostData(postId = "1", searchTerms = listOf("flat", "skopje"))
        val second = PostData(postId = "2", searchTerms = listOf("loft", "flat"))
        val posts = listOf(first, PostData(postId = "null", searchTerms = null),
            PostData(postId = "empty", searchTerms = emptyList()), second)
        assertEquals(listOf(first, second), ListingLogic.search(posts, "lat"))
        assertEquals(listOf(first), ListingLogic.search(posts, "kop"))
        assertEquals(emptyList<PostData>(), ListingLogic.search(posts, "Flat"))
        assertEquals(emptyList<PostData>(), ListingLogic.search(posts, " flat "))
    }

    @Test
    fun filterBoundsAreInclusiveAndConditionsCombineWithoutReordering() {
        val low = PostData(postId = "low", price = 100, rooms = 1, furnished = true, petFriendly = true)
        val middle = PostData(postId = "middle", price = 150, rooms = 2, furnished = true, petFriendly = false)
        val high = PostData(postId = "high", price = 200, rooms = 3, furnished = true, petFriendly = true)
        val posts = listOf(high, middle, low, PostData(postId = "outside", price = 201, rooms = 3))
        assertEquals(listOf(high, middle, low), ListingLogic.filter(posts, 100, 200, 1, 3, true, null))
        assertEquals(listOf(high, low), ListingLogic.filter(posts, 100, 200, 1, 3, true, true))
        assertEquals(listOf(middle), ListingLogic.filter(posts, 150, 150, 2, 2, true, false))
        assertEquals(emptyList<PostData>(), ListingLogic.filter(posts, 200, 100, null, null, null, null))
        assertEquals(posts, ListingLogic.filter(posts, null, null, null, null, null, null))
    }

    @Test
    fun filterPriceBoundsExcludeMissingPriceButNotMissingRooms() {
        val missingPrice = PostData(postId = "missing-price", rooms = 2)
        val valid = PostData(postId = "valid", price = 100, rooms = 2)
        val missingRooms = PostData(postId = "missing-rooms", price = 150)
        val outside = PostData(postId = "outside", price = 201, rooms = 2)
        val posts = listOf(missingPrice, valid, outside, missingRooms)

        assertEquals(listOf(valid, outside, missingRooms), ListingLogic.filter(posts, 100, null, null, null, null, null))
        assertEquals(listOf(valid, missingRooms), ListingLogic.filter(posts, null, 200, null, null, null, null))
        assertEquals(listOf(valid, missingRooms), ListingLogic.filter(posts, 100, 200, null, null, null, null))
    }

    @Test
    fun filterRoomBoundsExcludeMissingRoomsButNotMissingPrice() {
        val missingRooms = PostData(postId = "missing-rooms", price = 100)
        val valid = PostData(postId = "valid", price = 100, rooms = 2)
        val missingPrice = PostData(postId = "missing-price", rooms = 3)
        val outside = PostData(postId = "outside", price = 100, rooms = 4)
        val posts = listOf(missingRooms, valid, outside, missingPrice)

        assertEquals(listOf(valid, outside, missingPrice), ListingLogic.filter(posts, null, null, 2, null, null, null))
        assertEquals(listOf(valid, missingPrice), ListingLogic.filter(posts, null, null, null, 3, null, null))
        assertEquals(listOf(valid, missingPrice), ListingLogic.filter(posts, null, null, 2, 3, null, null))
    }

    @Test
    fun filterMixedIncompletePostsPreservesNoFilterAndOtherConstraints() {
        val missing = PostData(postId = "missing", furnished = null, petFriendly = null)
        val missingPrice = PostData(postId = "missing-price", rooms = 2, furnished = true, petFriendly = true)
        val valid = PostData(postId = "valid", price = 100, rooms = 2, furnished = true, petFriendly = true)
        val missingRooms = PostData(postId = "missing-rooms", price = 100, furnished = true, petFriendly = true)
        val wrongPet = PostData(postId = "wrong-pet", price = 100, rooms = 2, furnished = true, petFriendly = false)
        val posts = listOf(missing, missingPrice, valid, missingRooms, wrongPet)

        assertEquals(posts, ListingLogic.filter(posts, null, null, null, null, null, null))
        assertEquals(listOf(missingPrice, valid, missingRooms), ListingLogic.filter(posts, null, null, null, null, true, true))
        assertEquals(listOf(valid), ListingLogic.filter(posts, 100, 100, 2, 2, true, true))
        assertEquals(emptyList<PostData>(), ListingLogic.filter(listOf(missing), null, null, null, null, false, null))
    }

    @Test
    fun formParsesNumbersWithoutTrimmingAndUncheckedMeansNoFilter() {
        assertEquals(
            ListingFilters(null, null, -2, Int.MAX_VALUE, null, true),
            ListingLogic.filtersFromForm(" 10", "2147483648", "-2", "2147483647", false, true)
        )
        assertEquals(
            ListingFilters(null, 0, null, null, true, null),
            ListingLogic.filtersFromForm("", "+0", "1.5", "x", true, false)
        )
    }
}
