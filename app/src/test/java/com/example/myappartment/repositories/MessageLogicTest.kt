package com.example.myappartment.repositories

import com.example.myappartment.data.ConversationData
import com.example.myappartment.data.Message
import com.example.myappartment.data.createChatMessage
import org.junit.Assert.*
import org.junit.Test

class MessageLogicTest {
    @Test
    fun outgoingMessagePreservesInputAndProducesWriteSnapshot() {
        val message = createChatMessage("  Hello\n", " sender ", " receiver ", -12L, " post ", " Title ")!!
        val write = message.toMap()
        assertEquals(
            mapOf(
                "message" to "  Hello\n", "senderId" to " sender ", "receiverId" to " receiver ",
                "sendDate" to -12L, "messageId" to null, "isRead" to false,
                "postId" to " post ", "postTitle" to " Title "
            ),
            write
        )
        message.messageId = "assigned"
        assertNull(write["messageId"])
        assertEquals("assigned", message.toMap()["messageId"])
    }

    @Test
    fun constructionKeepsTextAndDiscardsOnlyBlankPostContext() {
        val message = createChatMessage(" text ", "a", "b", 0L, "\t", "title")!!
        assertEquals(" text ", message.message)
        assertNull(message.postId)
        assertNull(message.postTitle)
        val postOnly = createChatMessage("\n", "a", "b", Long.MAX_VALUE, "p", null)!!
        assertEquals("\n", postOnly.message)
        assertEquals("p", postOnly.postId)
        assertNull(postOnly.postTitle)
        assertEquals(Long.MAX_VALUE, postOnly.sendDate)
    }

    @Test
    fun constructionRejectsBlankParticipantsOrContent() {
        assertNull(createChatMessage("hi", null, "b", 1))
        assertNull(createChatMessage("hi", " \t", "b", 1))
        assertNull(createChatMessage("hi", "a", "\n", 1))
        assertNull(createChatMessage("\t", "a", "b", 1, " "))
    }

    @Test
    fun readUpdateTreatsOnlyTrueAsAlreadyRead() {
        assertTrue(MessageLogic.needsReadUpdate(Message(isRead = false)))
        assertTrue(MessageLogic.needsReadUpdate(Message(isRead = null)))
        assertFalse(MessageLogic.needsReadUpdate(Message(isRead = true)))
    }

    @Test
    fun listenerReadDecisionRequiresIncomingDirectionAndUnreadState() {
        assertTrue(MessageLogic.isIncomingUnread(Message(senderId = "other", receiverId = "me", isRead = null), "other", "me"))
        assertTrue(MessageLogic.isIncomingUnread(Message(senderId = "other", receiverId = "me", isRead = false), "other", "me"))
        assertFalse(MessageLogic.isIncomingUnread(Message(senderId = "other", receiverId = "me", isRead = true), "other", "me"))
        assertFalse(MessageLogic.isIncomingUnread(Message(senderId = "me", receiverId = "other"), "other", "me"))
        assertFalse(MessageLogic.isIncomingUnread(Message(senderId = "third", receiverId = "me"), "other", "me"))
        assertFalse(MessageLogic.isIncomingUnread(Message(senderId = "other", receiverId = null), "other", "me"))
        assertTrue(MessageLogic.isIncomingUnread(Message(senderId = "me", receiverId = "me"), "me", "me"))
    }

    @Test
    fun messageOrderingKeepsNullsFirstAndPreservesTiesAndIdentity() {
        val firstTie = Message(message = "first", sendDate = 5)
        val noDate = Message(message = "null", sendDate = null)
        val earlier = Message(message = "early", sendDate = -1)
        val secondTie = Message(message = "second", sendDate = 5)
        val input = listOf(firstTie, noDate, earlier, secondTie, firstTie)
        val sorted = MessageLogic.sortMessages(input)
        assertEquals(listOf(noDate, earlier, firstTie, secondTie, firstTie), sorted)
        assertSame(firstTie, sorted[2])
        assertSame(secondTie, sorted[3])
        assertSame(firstTie, sorted[4])
        assertSame(firstTie, input[0])
        assertTrue(MessageLogic.sortMessages(emptyList()).isEmpty())
    }

    @Test
    fun aggregationGroupsIncomingUnreadAndKeepsFirstMessagePerUser() {
        val firstA = Message("sent", "me", "a", 100, postId = "post", postTitle = "title")
        val firstB = Message("received", "b", "me", 90, isRead = null)
        val messages = listOf(
            firstA, firstB,
            Message("received", "a", "me", 80, isRead = false),
            Message("older", "a", "me", 70, isRead = null),
            Message("read", "a", "me", 60, isRead = true),
            Message("sent", "me", "b", 50, isRead = false),
            Message("unrelated", "x", "y", 40)
        )
        val result = MessageLogic.aggregate(messages, "me")
        assertEquals(listOf("a", "b"), result.latestMessageByUser.keys.toList())
        assertSame(firstA, result.latestMessageByUser["a"])
        assertSame(firstB, result.latestMessageByUser["b"])
        assertEquals(mapOf("a" to 2, "b" to 1), result.unreadByUser)
        assertEquals(3, result.unreadByUser.values.sum())
    }

    @Test
    fun aggregationUsesInputOrderRatherThanRecomputingLatestTimestamp() {
        val first = Message("first", "a", "me", null)
        val laterInList = Message("second", "a", "me", 999)
        val sameTime = Message("third", "b", "me", null)
        val result = MessageLogic.aggregate(listOf(first, laterInList, sameTime), "me")
        assertSame(first, result.latestMessageByUser["a"])
        assertEquals(listOf("a", "b"), result.latestMessageByUser.keys.toList())
        assertEquals(mapOf("a" to 2, "b" to 1), result.unreadByUser)
    }

    @Test
    fun aggregationPreservesNullBlankAndSelfParticipantBehavior() {
        val self = Message("self", "me", "me", isRead = null)
        val blank = Message("blank", "", "me")
        val result = MessageLogic.aggregate(
            listOf(
                Message(senderId = null, receiverId = "me"),
                Message(senderId = "me", receiverId = null),
                Message(senderId = null, receiverId = null),
                blank, self
            ), "me"
        )
        assertEquals(listOf("", "me"), result.latestMessageByUser.keys.toList())
        assertSame(blank, result.latestMessageByUser[""])
        assertSame(self, result.latestMessageByUser["me"])
        assertEquals(mapOf("" to 1, "me" to 1), result.unreadByUser)
        assertTrue(MessageLogic.aggregate(emptyList(), "me").latestMessageByUser.isEmpty())
    }

    @Test
    fun clearingUnreadOnlyCopiesMatchingConversationsInPlace() {
        val a = ConversationData(otherUserId = "a", unreadCount = 3, lastMessage = "keep")
        val b = ConversationData(otherUserId = "b", unreadCount = 2)
        val anotherA = ConversationData(otherUserId = "a", unreadCount = 0)
        val result = MessageLogic.clearUnread(listOf(a, b, anotherA), "a")
        assertEquals(listOf(a.copy(unreadCount = 0), b, anotherA), result)
        assertNotSame(a, result[0])
        assertSame(b, result[1])
        assertNotSame(anotherA, result[2])
        assertEquals(2, result.sumOf { it.unreadCount })
        assertEquals(3, a.unreadCount)
        assertSame(b, MessageLogic.clearUnread(listOf(b), "missing").single())
    }
}
