package com.example.myappartment.data

import com.google.firebase.firestore.PropertyName

data class Message(
    var message: String? = "",
    var senderId: String? = "",
    var receiverId: String? = "",
    var sendDate: Long? = null,
    var messageId: String? = null,
    @get:PropertyName("isRead")
    @set:PropertyName("isRead")
    var isRead: Boolean? = false,
    var postId: String? = null,
    var postTitle: String? = null
) {
    fun toMap() = mapOf(
        "message" to message,
        "senderId" to senderId,
        "receiverId" to receiverId,
        "sendDate" to sendDate,
        "messageId" to messageId,
        "isRead" to isRead,
        "postId" to postId,
        "postTitle" to postTitle,
    )
}

fun createChatMessage(
    text: String,
    senderId: String?,
    receiverId: String,
    sendDate: Long,
    postId: String? = null,
    postTitle: String? = null
): Message? {
    val sharedPostId = postId?.takeIf { it.isNotBlank() }
    if (senderId.isNullOrBlank() || receiverId.isBlank() || (text.isBlank() && sharedPostId == null)) return null
    return Message(
        message = text,
        senderId = senderId,
        receiverId = receiverId,
        sendDate = sendDate,
        postId = sharedPostId,
        postTitle = if (sharedPostId != null) postTitle else null
    )
}
