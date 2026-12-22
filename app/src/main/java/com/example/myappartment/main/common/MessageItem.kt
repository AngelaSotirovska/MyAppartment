package com.example.myappartment.main.common

import android.text.format.DateFormat
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.myappartment.R
import com.example.myappartment.data.Message
import com.example.myappartment.viewModel.UserViewModel
import java.util.Date

@Composable
fun MessageItem(msg: Message, vm: UserViewModel, otherUserImage: String?, onOpenPost: (String) -> Unit) {
    val isSentByCurrentUser = msg.senderId == vm.userData.value?.userId

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isSentByCurrentUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isSentByCurrentUser) {
            UserImageCard(
                userImage = otherUserImage,
                modifier = Modifier
                    .size(40.dp)
                    .border(1.5.dp, MaterialTheme.colors.secondary, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        MessageBubble(
            msg = msg,
            isSentByCurrentUser = isSentByCurrentUser,
            onOpenPost = onOpenPost,
            modifier = Modifier.weight(1f, fill = false).widthIn(max = 320.dp)
        )

        if (isSentByCurrentUser) {
            Spacer(modifier = Modifier.width(8.dp))
            UserImageCard(
                userImage = vm.userData.value?.imageUrl,
                modifier = Modifier
                    .size(40.dp)
                    .border(1.5.dp, MaterialTheme.colors.secondary, CircleShape)
            )
        }
    }
}

@Composable
internal fun MessageBubble(
    msg: Message,
    isSentByCurrentUser: Boolean,
    onOpenPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colors
    val bubbleColor = if (isSentByCurrentUser) {
        colors.primary.copy(alpha = 0.22f).compositeOver(colors.surface)
    } else {
        colors.onSurface.copy(alpha = 0.07f).compositeOver(colors.surface)
    }
    val shape = if (isSentByCurrentUser) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
    }

    Surface(modifier = modifier, shape = shape, color = bubbleColor, contentColor = colors.onSurface) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            msg.postId?.takeIf { it.isNotBlank() }?.let { postId ->
                val title = msg.postTitle?.takeIf { it.isNotBlank() } ?: stringResource(R.string.postFallback)
                Text(
                    text = stringResource(R.string.sharedPost, title),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .border(1.dp, colors.onSurface.copy(alpha = 0.4f), MaterialTheme.shapes.small)
                        .clickable(role = Role.Button) { onOpenPost(postId) }
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.body2,
                    fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline
                )
            }
            msg.message?.takeIf { it.isNotBlank() }?.let { text ->
                Text(text = text, color = colors.onSurface, style = MaterialTheme.typography.body1)
            }
            msg.sendDate?.let { sendDate ->
                val time = DateFormat.getTimeFormat(LocalContext.current).format(Date(sendDate))
                Text(
                    text = time,
                    modifier = Modifier.align(Alignment.End),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.caption
                )
            }
        }
    }
}
