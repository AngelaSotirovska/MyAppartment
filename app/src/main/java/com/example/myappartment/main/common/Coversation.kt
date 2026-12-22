package com.example.myappartment.main.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myappartment.data.Message
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun Conversation(messages: List<Message>, vm: UserViewModel, otherUserImage: String?, onOpenPost: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        messages.filter { !it.message.isNullOrBlank() || !it.postId.isNullOrBlank() }.forEach { message ->
            MessageItem(
                msg = message,
                vm = vm,
                otherUserImage = otherUserImage,
                onOpenPost = onOpenPost
            )
        }
    }
}