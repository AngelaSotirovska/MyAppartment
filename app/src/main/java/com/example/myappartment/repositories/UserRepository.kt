package com.example.myappartment.repositories

import android.net.Uri
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.example.myappartment.Event
import com.example.myappartment.ThemeState
import com.example.myappartment.data.ConversationData
import com.example.myappartment.data.Message
import com.example.myappartment.data.UserData
import com.example.myappartment.repositories.exception.ExceptionHandler
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

const val USERS = "users"

@Singleton
class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage
) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val signedIn = mutableStateOf(false)
    val inProgress = mutableStateOf(false)
    val userData = mutableStateOf<UserData?>(null)
    val getUserDataById = mutableStateOf<UserData?>(null)
    val getUserDataByIdLoading = mutableStateOf(false)
    val popupNotification = mutableStateOf<Event<String>?>(null)
    val conversationMessages = mutableStateOf<List<Message>>(listOf())
    val allConversations = mutableStateOf<List<ConversationData>>(listOf())
    val unreadCount = mutableStateOf(0)
    private val userCache = mutableMapOf<String, UserData?>()

    init {
        auth.signOut()
        signedIn.value = currentUser != null
        currentUser?.uid?.let { uid ->
            getUserData(uid)
        }
    }

    fun onSignup(username: String, email: String, password: String) {
        inProgress.value = true

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            popupNotification.value =
                Event(ExceptionHandler.handleException(customMessage = "Please fill in all the data"))
            return
        }

        db.collection(USERS).whereEqualTo("username", username).get()
            .addOnSuccessListener { documents ->
                if (documents.size() > 0) {
                    popupNotification.value =
                        Event(ExceptionHandler.handleException(customMessage = "Username already exists"))
                    inProgress.value = false
                } else {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                createOrUpdateProfile(username = username, darkMode = false)
                                signedIn.value = true
                            } else {
                                popupNotification.value = Event(
                                    ExceptionHandler.handleException(
                                        task.exception, "Sign up failed"
                                    )
                                )

                            }
                            inProgress.value = false
                        }
                }
            }.addOnFailureListener {}
    }

    fun onLogin(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            popupNotification.value =
                Event(ExceptionHandler.handleException(customMessage = "Please fill in all the data"))
            return
        }

        inProgress.value = true
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                signedIn.value = true
                inProgress.value = false
                auth.currentUser?.uid?.let { uid ->
                    getUserData(uid)
                }
            } else {
                popupNotification.value = Event(
                    ExceptionHandler.handleException(task.exception, "Login failed")
                )
                inProgress.value = false
            }
        }.addOnFailureListener { exc ->
            popupNotification.value = Event(ExceptionHandler.handleException(exc, "Login failed"))
            inProgress.value = false
        }
    }

    fun createOrUpdateProfile(
        name: String? = null,
        username: String? = null,
        lastName: String? = null,
        contactNumber: String? = null,
        darkMode: Boolean? = null,
        imageUrl: String? = null,
    ) {
        val uid = currentUser?.uid
        val userData = UserData(
            userId = uid,
            name = name ?: userData.value?.name,
            lastName = lastName ?: userData.value?.lastName,
            username = username ?: userData.value?.username,
            imageUrl = imageUrl ?: userData.value?.imageUrl,
            contactNumber = contactNumber ?: userData.value?.contactNumber,
            darkMode = darkMode ?: userData.value?.darkMode
        )
        uid?.let { uid ->
            inProgress.value = true
            db.collection(USERS).document(uid).get().addOnSuccessListener {
                if (it.exists()) {
                    it.reference.update(userData.toMap()).addOnSuccessListener {
                        this.userData.value = userData
                        inProgress.value = false
                    }.addOnFailureListener {
                        popupNotification.value =
                            Event(ExceptionHandler.handleException(it, "Cannot update user"))
                        inProgress.value = false
                    }
                } else {
                    db.collection(USERS).document(uid).set(userData).addOnSuccessListener {
                        getUserData(uid)
                        inProgress.value = false

                    }.addOnFailureListener { exc ->
                        popupNotification.value =
                            Event(ExceptionHandler.handleException(exc, "Unable to create user"))
                    }

                }
            }.addOnFailureListener { exc ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(exc, "Cannot create user"))
                inProgress.value = false
            }
        }
    }

    private fun getUserData(uid: String) {
        inProgress.value = true
        db.collection(USERS).document(uid).get().addOnSuccessListener {
            val user = it.toObject<UserData>()
            userData.value = user
            inProgress.value = false
            ThemeState.darkModeState.value = userData.value?.darkMode!!
        }.addOnFailureListener { exc ->
            inProgress.value = false
            popupNotification.value =
                Event(ExceptionHandler.handleException(exc, "Cannot retrieve user data"))
        }
    }

    fun uploadImage(uri: Uri, onSuccess: (Uri) -> Unit) {
        inProgress.value = true;

        val storageReference = storage.reference
        val uuid = UUID.randomUUID()
        val imageReference = storageReference.child("images/$uuid")
        val uploadTask = imageReference.putFile(uri)

        uploadTask.addOnSuccessListener {
            val result = it.metadata?.reference?.downloadUrl
            result?.addOnSuccessListener(onSuccess)
        }.addOnFailureListener { exc ->
            popupNotification.value =
                Event(ExceptionHandler.handleException(exc, "Unable to upload image"))
            inProgress.value = false
        }
    }

    fun changeMode(darkMode: Boolean) {
        inProgress.value = true
        val uid = auth.currentUser?.uid


        uid?.let { uid ->
            inProgress.value = true
            db.collection(USERS).document(uid).get().addOnSuccessListener {
                ThemeState.darkModeState.value = darkMode
                it.reference.update("darkMode", darkMode)
                inProgress.value = false
            }.addOnFailureListener { exc ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(exc, "Cannot change screen mode."))
                inProgress.value = false
            }
        }
    }


    fun logOut() {
        auth.signOut();
        signedIn.value = false
        userData.value = null
        popupNotification.value = Event("Logged out")
    }

    fun getUserById(userId: String?) {
        getUserDataByIdLoading.value = true
        if (userId != null) {
            db.collection(USERS).document(userId).get().addOnSuccessListener {
                getUserDataById.value = it.toObject<UserData>()
                getUserDataByIdLoading.value = false
            }.addOnFailureListener { exc ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(exc, "Cannot retrieve user data"))
                getUserDataByIdLoading.value = false
            }
        }
    }

    fun sendMessage(message: Message) {
        db.collection("messages")
            .add(message.toMap())
            .addOnSuccessListener { docRef ->
                message.messageId = docRef.id
                message.receiverId?.let { it1 -> getConversationMessages(it1) }
            }
            .addOnFailureListener { e ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(e, "Cannot send message"))
            }
    }

    fun markMessagesAsRead(otherUserId: String) {
        val currentUserId = currentUser?.uid ?: return

        db.collection("messages")
            .whereEqualTo("senderId", otherUserId)
            .whereEqualTo("receiverId", currentUserId)
            .get()
            .addOnSuccessListener { documents ->
                val batch = db.batch()
                var hasUpdates = false
                documents.forEach { doc ->
                    val message = doc.toObject<Message>()
                    if (message.isRead != true) {
                        batch.update(db.collection("messages").document(doc.id), "isRead", true)
                        hasUpdates = true
                    }
                }
                if (hasUpdates) {
                    batch.commit()
                        .addOnSuccessListener {
                            clearUnreadForConversationLocally(otherUserId)
                            fetchAllConversations()
                        }
                        .addOnFailureListener { exc ->
                            popupNotification.value =
                                Event(ExceptionHandler.handleException(exc, "Cannot mark messages as read"))
                        }
                } else {
                    clearUnreadForConversationLocally(otherUserId)
                    fetchAllConversations()
                }
            }
            .addOnFailureListener { exc ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(exc, "Cannot mark messages as read"))
            }
    }

    private fun clearUnreadForConversationLocally(otherUserId: String) {
        val updatedConversations = allConversations.value.map { conversation ->
            if (conversation.otherUserId == otherUserId) {
                conversation.copy(unreadCount = 0)
            } else {
                conversation
            }
        }
        allConversations.value = updatedConversations
        unreadCount.value = updatedConversations.sumOf { it.unreadCount }
    }

    fun getConversationMessages(otherUserId: String) {
        val currentUserId = currentUser?.uid ?: return
        
        // Fetch messages sent by current user to other user
        db.collection("messages")
            .whereEqualTo("senderId", currentUserId)
            .whereEqualTo("receiverId", otherUserId).get().addOnSuccessListener { sentDocuments ->
                
                // Fetch messages received by current user from other user
                db.collection("messages")
                    .whereEqualTo("senderId", otherUserId)
                    .whereEqualTo("receiverId", currentUserId).get().addOnSuccessListener { receivedDocuments ->
                        
                        // Combine both lists and sort by timestamp
                        val allMessages = mutableListOf<Message>()
                        
                        sentDocuments.forEach { doc ->
                            val message = doc.toObject<Message>()
                            allMessages.add(message)
                        }
                        
                        receivedDocuments.forEach { doc ->
                            val message = doc.toObject<Message>()
                            allMessages.add(message)
                        }
                        
                        val sortedMessages = allMessages.sortedBy { it.sendDate }
                        conversationMessages.value = sortedMessages
                    }.addOnFailureListener { exc ->
                        popupNotification.value =
                            Event(ExceptionHandler.handleException(customMessage = "Unable to fetch messages"))
                    }
            }.addOnFailureListener { exc ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(customMessage = "Unable to fetch messages"))
            }
    }

    private fun convertMessages(documents: QuerySnapshot, messagesState: MutableState<List<Message>>) {
        val newMessages = mutableListOf<Message>()
        documents.forEach { doc ->
            val message = doc.toObject<Message>()
            newMessages.add(message)
        }
        val sortedMessages = newMessages.sortedBy { it.sendDate }
        messagesState.value = sortedMessages
    }

    fun listenForConversationMessages(otherUserId: String) {
        val currentUserId = currentUser?.uid ?: return
        
        db.collection("messages").addSnapshotListener { snapshot, error ->
            if (error != null) {
                popupNotification.value =
                    Event(ExceptionHandler.handleException(error, "Error listening for messages"))
                return@addSnapshotListener
            }
            
            if (snapshot != null) {
                val allMessages = mutableListOf<Message>()
                
                snapshot.documents.forEach { doc ->
                    val message = doc.toObject<Message>()
                    // Include messages between current user and other user (both directions)
                    if ((message?.senderId == currentUserId && message.receiverId == otherUserId) ||
                        (message?.senderId == otherUserId && message.receiverId == currentUserId)) {
                        // While this chat is open, any incoming message should be marked as read.
                        if (message.senderId == otherUserId &&
                            message.receiverId == currentUserId &&
                            message.isRead != true
                        ) {
                            db.collection("messages").document(doc.id).update("isRead", true)
                        }
                        allMessages.add(message)
                    }
                }
                
                val sortedMessages = allMessages.sortedBy { it.sendDate }
                conversationMessages.value = sortedMessages
            }
        }
    }

    fun getUser(userId: String, callback: (UserData?) -> Unit) {
        db.collection(USERS).document(userId).get().addOnSuccessListener {
            if (it.exists()) {
                val user = it.toObject<UserData>()
                callback(user)
            } else {
                callback(null)
            }
        }.addOnFailureListener {
            callback(null)
        }
    }

    fun fetchAllConversations() {
        db.collection("messages")
            .orderBy("sendDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val messages = documents.map { it.toObject<Message>() }
                updateConversationState(messages)
            }
            .addOnFailureListener { exc ->
                popupNotification.value =
                    Event(ExceptionHandler.handleException(exc, "Cannot fetch conversations"))
            }
    }

    fun listenForAllConversations() {
        db.collection("messages")
            .orderBy("sendDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    popupNotification.value =
                        Event(ExceptionHandler.handleException(error, "Cannot listen to conversations"))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { it.toObject<Message>() }
                    updateConversationState(messages)
                }
            }
    }

    private fun updateConversationState(messages: List<Message>) {
        val currentUserId = currentUser?.uid ?: return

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

            val isUnreadForCurrentUser = message.receiverId == currentUserId && message.isRead != true
            if (isUnreadForCurrentUser) {
                unreadByUser[otherUserId] = (unreadByUser[otherUserId] ?: 0) + 1
            }
        }

        unreadCount.value = unreadByUser.values.sum()

        val baseConversations = latestMessageByUser.map { (otherUserId, message) ->
            val cachedUser = userCache[otherUserId]
            ConversationData(
                conversationId = "$currentUserId-$otherUserId",
                otherUserId = otherUserId,
                otherUserName = cachedUser?.username ?: cachedUser?.name ?: "Unknown",
                otherUserImage = cachedUser?.imageUrl,
                lastMessage = message.message,
                lastMessageTime = message.sendDate,
                unreadCount = unreadByUser[otherUserId] ?: 0,
                lastSenderId = message.senderId
            )
        }.sortedByDescending { it.lastMessageTime }

        allConversations.value = baseConversations

        latestMessageByUser.keys.forEach { otherUserId ->
            if (userCache.containsKey(otherUserId)) return@forEach
            db.collection(USERS).document(otherUserId).get().addOnSuccessListener { userDoc ->
                val otherUser = userDoc.toObject<UserData>()
                userCache[otherUserId] = otherUser
                allConversations.value = allConversations.value.map { conversation ->
                    if (conversation.otherUserId == otherUserId) {
                        conversation.copy(
                            otherUserName = otherUser?.username ?: otherUser?.name ?: "Unknown",
                            otherUserImage = otherUser?.imageUrl
                        )
                    } else {
                        conversation
                    }
                }
            }
        }
    }
}