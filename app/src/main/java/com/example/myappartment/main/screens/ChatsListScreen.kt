package com.example.myappartment.main.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.border
import com.example.myappartment.main.common.UserImageCard
import com.example.myappartment.R
import com.example.myappartment.DestinationScreen
import com.example.myappartment.data.ConversationData
import com.example.myappartment.viewModel.UserViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatsListScreen(navController: NavController, vm: UserViewModel) {
    val conversations by vm.allConversations
    
    LaunchedEffect(Unit) {
        vm.listenForAllConversations()
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.messages),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Divider()
        
        if (conversations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.noMessages), fontSize = 16.sp)
                    Text(stringResource(R.string.startConversation), fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn {
                items(conversations) { conversation ->
                    ConversationItem(
                        conversation = conversation,
                        onClick = {
                            conversation.otherUserId?.let { userId ->
                                navController.navigate(DestinationScreen.Chat.createRoute(userId))
                            }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
fun ConversationItem(
    conversation: ConversationData,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserImageCard(
                userImage = conversation.otherUserImage,
                modifier = Modifier
                    .size(56.dp)
                    .border(1.5.dp, MaterialTheme.colors.secondary, CircleShape)
            )
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = conversation.otherUserName ?: stringResource(R.string.unknownUser),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = if (conversation.lastPostId != null && conversation.lastMessage.isNullOrBlank()) {
                        stringResource(R.string.sharedPost, conversation.lastPostTitle?.takeIf { it.isNotBlank() } ?: stringResource(R.string.postFallback))
                    } else conversation.lastMessage.orEmpty(),
                    maxLines = 1,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = formatMessageTime(conversation.lastMessageTime),
                fontSize = 12.sp,
                color = Color.Gray
            )
            
            if (conversation.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(MaterialTheme.colors.primary, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = conversation.unreadCount.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun formatMessageTime(timestamp: Long?): String {
    if (timestamp == null) return ""
    
    val date = Date(timestamp)
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(date)
}
