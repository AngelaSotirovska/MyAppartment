package com.example.myappartment.data

data class ConversationData(
    val conversationId: String? = null,
    val otherUserId: String? = null,
    val otherUserName: String? = null,
    val otherUserImage: String? = null,
    val lastMessage: String? = null,
    val lastMessageTime: Long? = null,
    val unreadCount: Int = 0,
    val lastSenderId: String? = null,
    val lastPostId: String? = null,
    val lastPostTitle: String? = null
) {
    fun toMap() = mapOf(
        "conversationId" to conversationId,
        "otherUserId" to otherUserId,
        "otherUserName" to otherUserName,
        "otherUserImage" to otherUserImage,
        "lastMessage" to lastMessage,
        "lastMessageTime" to lastMessageTime,
        "unreadCount" to unreadCount,
        "lastSenderId" to lastSenderId
    )
}
