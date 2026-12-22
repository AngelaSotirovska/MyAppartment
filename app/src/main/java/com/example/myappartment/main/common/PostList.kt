package com.example.myappartment.main.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myappartment.data.PostData
import com.example.myappartment.R
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun PostList(
    vm: UserViewModel,
    isContextLoading: Boolean,
    postsLoading: Boolean,
    posts: List<PostData>,
    modifier: Modifier,
    noPostsMessage: String,
    onPostClick: (PostData) -> Unit
) {
    if (postsLoading) {
        ProgressSpinner()
    } else if (posts.isEmpty()) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!isContextLoading) {
                Text(text = noPostsMessage)
            }
        }
    } else {
        LazyColumn(modifier = modifier) {
            items(items = posts) { post ->
                PostItem(item = post, vm = vm, onPostClick = onPostClick)
            }
        }
    }
}

@Composable
fun PostItem(item: PostData, vm: UserViewModel, onPostClick: (PostData) -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(8.dp)
            .clickable { item?.let { post -> onPostClick(post) } },
        shape = MaterialTheme.shapes.medium,
        elevation = 5.dp,
        backgroundColor = MaterialTheme.colors.secondary
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ImageComposable(
                data = item.postImage, modifier = Modifier
                    .size(140.dp)
                    .padding(8.dp), contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.title ?: "",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 2
                )
                Text(
                    text = stringResource(
                        R.string.postCardDetails,
                        item.rooms ?: 0,
                        item.squareFootage ?: ""
                    ),
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.caption
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.furnished == true) {
                        Text(
                            text = stringResource(R.string.furnished),
                            fontSize = 12.sp,
                            style = MaterialTheme.typography.caption
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.monthlyPrice, item.price ?: ""),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}