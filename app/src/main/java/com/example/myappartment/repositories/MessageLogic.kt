package com.example.myappartment.repositories

import com.example.myappartment.data.ConversationData
import com.example.myappartment.data.Message

internal data class MessageAggregation(
    val latestMessageByUser: Map<String, Message>,
    val unreadByUser: Map<String, Int>
)

internal object MessageLogic {
    fun needsReadUpdate(message: Message): Boolean = message.isRead != true

    fun sortMessages(messages: List<Message>): List<Message> = messages.sortedBy { it.sendDate }

    fun isIncomingUnread(message: Message, otherUserId: String, currentUserId: String): Boolean =
        message.senderId == otherUserId &&
            message.receiverId == currentUserId &&
            needsReadUpdate(message)

    fun aggregate(messages: List<Message>, currentUserId: String): MessageAggregation {
        val latestMessageByUser = mutableMapOf<String, Message>()
        val unreadByUser = mutableMapOf<String, Int>()

        messages.forEach { message ->
            val isRelevant = message.senderId == currentUserId || message.receiverId == currentUserId
            if (!isRelevant) return@forEach

            val otherUserId = if (message.senderId == currentUserId) message.receiverId else message.senderId
            if (otherUserId == null) return@forEach

            if (!latestMessageByUser.containsKey(otherUserId)) {
                latestMessageByUser[otherUserId] = message
            }

            if (message.receiverId == currentUserId && needsReadUpdate(message)) {
                unreadByUser[otherUserId] = (unreadByUser[otherUserId] ?: 0) + 1
            }
        }

        return MessageAggregation(latestMessageByUser, unreadByUser)
    }

    fun clearUnread(conversations: List<ConversationData>, otherUserId: String): List<ConversationData> =
        conversations.map { conversation ->
            if (conversation.otherUserId == otherUserId) {
                conversation.copy(unreadCount = 0)
            } else {
                conversation
            }
        }
}
