package com.example.myappartment.data

import org.junit.Assert.*
import org.junit.Test

class MessageTest {
    @Test
    fun postOnlyMessagePersistsContextForBothParticipants() {
        val message = createChatMessage("", "sender", "recipient", 123L, "post-1", "Apartment")!!
        assertEquals("sender", message.toMap()["senderId"])
        assertEquals("recipient", message.toMap()["receiverId"])
        assertEquals("post-1", message.toMap()["postId"])
        assertEquals("Apartment", message.toMap()["postTitle"])
        assertEquals(123L, message.toMap()["sendDate"])
        assertEquals(false, message.toMap()["isRead"])
    }

    @Test
    fun textAndDifferentPostsRemainDistinct() {
        val first = createChatMessage("Interested", "a", "b", 1, "one", "First")!!
        val second = createChatMessage("Interested", "a", "b", 2, "two", "Second")!!
        assertEquals("Interested", first.message)
        assertNotEquals(first.toMap()["postId"], second.toMap()["postId"])
    }

    @Test
    fun dismissedPostProducesNormalMessageAndEmptyMessagesAreRejected() {
        val message = createChatMessage("Hello", "a", "b", 1)!!
        assertNull(message.postId)
        assertNull(message.postTitle)
        assertNull(createChatMessage(" ", "a", "b", 1))
        assertNull(createChatMessage("", "a", "b", 1, " "))
        assertNull(createChatMessage("", null, "b", 1, "one"))
        assertNull(createChatMessage("", "a", "", 1, "one"))
        assertNull(createChatMessage("Hello", "a", "b", 1, null, "orphan title")!!.postTitle)
    }

    @Test
    fun oldMessagesDefaultToNoPost() {
        val message = Message()
        assertNull(message.postId)
        assertNull(message.postTitle)
    }
}
