package com.example.myappartment.main.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.TextButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.myappartment.DestinationScreen
import com.example.myappartment.R
import com.example.myappartment.data.createChatMessage
import com.example.myappartment.data.PostData
import com.example.myappartment.data.UserData
import com.example.myappartment.main.common.Conversation
import com.example.myappartment.main.common.UserImageCard
import com.example.myappartment.viewModel.UserViewModel
class ChatDraftViewModel : ViewModel() {
    var sending by mutableStateOf(false)
}

@Composable
fun ChatScreen(navController: NavController, vm: UserViewModel, otherUserId: String, savedStateHandle: SavedStateHandle, draft: ChatDraftViewModel) {
    val scrollState = rememberScrollState()
    val message by savedStateHandle.getStateFlow("messageDraft", "").collectAsState()
    val pendingPost by savedStateHandle.getStateFlow<PostData?>("pendingPost", null).collectAsState()
    val sending = draft.sending
    var otherUser by remember(otherUserId) { mutableStateOf<UserData?>(null) }
    val messages by vm.conversationMessages
    val lifecycleOwner = LocalLifecycleOwner.current
    
    LaunchedEffect(otherUserId) {
        vm.markMessagesAsRead(otherUserId)
        vm.getUser(otherUserId) { otherUser = it }
    }

    KeepChatAtBottom(scrollState, otherUserId)

    DisposableEffect(lifecycleOwner, otherUserId) {
        val listener = vm.listenForConversationMessages(otherUserId)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.markMessagesAsRead(otherUserId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            listener?.remove()
        }
    }

    val send = {
        val senderId = vm.userData.value?.userId
        val post = pendingPost
        val outgoing = createChatMessage(message, senderId, otherUserId, System.currentTimeMillis(), post?.postId, post?.title)
        if (!draft.sending && outgoing != null) {
            draft.sending = true
            vm.sendMessage(
                outgoing
            ) { success ->
                if (success) {
                    savedStateHandle["messageDraft"] = ""
                    savedStateHandle["pendingPost"] = null
                }
                draft.sending = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background)) {
        ChatHeader(
            name = otherUser?.username?.takeIf { it.isNotBlank() }
                ?: otherUser?.name?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.unknownUser),
            imageUrl = otherUser?.imageUrl,
            onBack = { navController.popBackStack() }
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp)
        ) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.noMessages), style = MaterialTheme.typography.subtitle1)
                    Text(
                        stringResource(R.string.startConversation),
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.7f)
                    )
                }
            } else {
                Conversation(
                    messages = messages,
                    vm = vm,
                    otherUserImage = otherUser?.imageUrl,
                    onOpenPost = { navController.navigate(DestinationScreen.SharedPost.createRoute(it)) }
                )
            }
        }
        ChatComposer(
            message = message,
            onMessageChange = { savedStateHandle["messageDraft"] = it },
            pendingPost = pendingPost,
            onRemovePost = { savedStateHandle["pendingPost"] = null },
            sending = sending,
            canSend = !sending && !vm.userData.value?.userId.isNullOrBlank() &&
                (message.isNotBlank() || pendingPost != null),
            onSend = send
        )
    }
}

@Composable
internal fun KeepChatAtBottom(scrollState: ScrollState, conversationId: String) {
    val nearBottomDistance = with(LocalDensity.current) { 48.dp.roundToPx() }
    LaunchedEffect(scrollState, conversationId, nearBottomDistance) {
        var previousMax = 0
        snapshotFlow { scrollState.maxValue }.collect { max ->
            if (max != Int.MAX_VALUE) {
                if (previousMax == 0 || scrollState.value >= previousMax - nearBottomDistance) {
                    scrollState.scrollTo(max)
                }
                previousMax = max
            }
        }
    }
}

@Composable
internal fun ChatHeader(name: String, imageUrl: String?, onBack: () -> Unit) {
    Surface(color = MaterialTheme.colors.surface, elevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            UserImageCard(userImage = imageUrl, modifier = Modifier.size(40.dp))
            Text(
                text = name,
                modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                style = MaterialTheme.typography.subtitle1,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun ChatComposer(
    message: String,
    onMessageChange: (String) -> Unit,
    pendingPost: PostData?,
    onRemovePost: () -> Unit,
    sending: Boolean,
    canSend: Boolean,
    onSend: () -> Unit
) {
    Surface(color = MaterialTheme.colors.surface, elevation = 4.dp) {
        Column {
            pendingPost?.let { post ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.sharePostPrompt, post.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.postFallback)),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.body2
                    )
                    TextButton(onClick = onRemovePost, enabled = !sending) {
                        Text(stringResource(R.string.removePost))
                    }
                }
                Divider()
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = message,
                    onValueChange = onMessageChange,
                    enabled = !sending,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.typeMessage)) },
                    shape = RoundedCornerShape(20.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Send,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() })
                )
                Button(
                    onClick = onSend,
                    enabled = canSend,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(stringResource(R.string.send))
                }
            }
        }
    }
}