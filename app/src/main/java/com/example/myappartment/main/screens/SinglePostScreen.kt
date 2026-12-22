package com.example.myappartment.main.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myappartment.*
import com.example.myappartment.R
import com.example.myappartment.data.PostData
import com.example.myappartment.data.UserData
import com.example.myappartment.main.common.LineDivider
import com.example.myappartment.main.common.ImageComposable
import com.example.myappartment.main.common.ProgressSpinner
import com.example.myappartment.main.common.UserImageCard
import com.example.myappartment.viewModel.PostViewModel
import com.example.myappartment.viewModel.UserViewModel
import java.text.SimpleDateFormat
import java.util.*

val showSideSettings = mutableStateOf(false)

@Composable
fun SinglePostScreen(
    navController: NavController, vm: UserViewModel, postVm: PostViewModel, post: PostData
) {
    var loadedPost by remember(post.postId) { mutableStateOf<PostData?>(null) }
    var loading by remember(post.postId) { mutableStateOf(true) }
    var loadFailed by remember(post.postId) { mutableStateOf(false) }
    var userData by remember(post.postId) { mutableStateOf<UserData?>(null) }
    LaunchedEffect(post.postId) {
        val id = post.postId
        if (id.isNullOrBlank()) {
            loading = false
        } else {
            postVm.loadPost(id) { result ->
                loadedPost = result.getOrNull()
                loadFailed = result.isFailure
                loading = false
                loadedPost?.userId?.let { vm.getUser(it) { user -> userData = user } }
            }
        }
    }

    val scrollState = rememberScrollState()

    if (loading) ProgressSpinner()
    post.let {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.back),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable { navController.popBackStack() })

                if (loadedPost?.userId != null && loadedPost?.userId == vm.userData.value?.userId) {
                    IconButton(onClick = {
                        showSideSettings.value = true
                    }) {
                        Icon(Icons.Filled.MoreVert, null)
                    }
                }
            }
            LineDivider()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .fillMaxWidth()
            ) {
                loadedPost?.let { it1 ->
                    SinglePostDisplay(
                        navController = navController,
                        vm = vm,
                        post = it1,
                        user = userData,
                        isCurrentUser = vm.userData.value?.userId != null && it1.userId != null && vm.userData.value?.userId != it1.userId
                    )
                }
                if (!loading && loadedPost == null) {
                    Text(stringResource(if (loadFailed) R.string.postLoadFailed else R.string.postNoLongerAvailable))
                }
            }
        }
        if (showSideSettings.value) {
            loadedPost?.let { SideSettingsDropdown(navController, postVm, it) }
        }
    }
}

@SuppressLint("SimpleDateFormat")
@Composable
fun SinglePostDisplay(
    navController: NavController,
    vm: UserViewModel,
    post: PostData,
    user: UserData?,
    isCurrentUser: Boolean?
) {
    val date = post.time?.let { Date(it) } ?: Date()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy hh:mm").format(date)
    val resources = LocalContext.current.resources
    val rooms = post.rooms ?: 0
    val roomsText = resources.getQuantityString(R.plurals.rooms_format, rooms, rooms)
    val squareFootageText = post.squareFootage?.let { stringResource(R.string.squareMeter, it) }.orEmpty()
    val priceText = post.price?.let { stringResource(R.string.priceEuros, it) }.orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            backgroundColor = MaterialTheme.colors.secondary
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserImageCard(
                        userImage = user?.imageUrl,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = user?.username ?: "",
                        modifier = Modifier.padding(start = 10.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = stringResource(R.string.createdOn, dateFormat),
                    style = MaterialTheme.typography.caption
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = post.title ?: "",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    navController.currentBackStackEntry?.savedStateHandle?.set(
                        key = "imageUrl", value = post.postImage
                    )
                    navigateTo(
                        navController = navController,
                        destination = DestinationScreen.OpenImage
                    )
                }
        ) {
            ImageComposable(
                data = post.postImage,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_zoom_in),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            backgroundColor = MaterialTheme.colors.secondary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = stringResource(R.string.postCardDetails, rooms, post.squareFootage ?: ""))
                if (priceText.isNotBlank()) {
                    Text(
                        text = priceText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                if (post.furnished == true || post.petFriendly == true) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (post.furnished == true) {
                            Text(
                                text = stringResource(R.string.furnished),
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colors.background)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        if (post.petFriendly == true) {
                            Text(
                                text = stringResource(R.string.petFriendly),
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colors.background)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            backgroundColor = MaterialTheme.colors.secondary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (post.location.isNullOrBlank().not()) {
                    Text(
                        text = post.location ?: "",
                        style = MaterialTheme.typography.body2
                    )
                }
                Text(text = post.description ?: "", style = MaterialTheme.typography.body1)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            backgroundColor = MaterialTheme.colors.secondary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val contactNumber = user?.contactNumber
                if (contactNumber != null) {
                    Text(text = stringResource(R.string.contact, contactNumber))
                }
                Text(text = roomsText)
                if (squareFootageText.isNotBlank()) {
                    Text(text = squareFootageText)
                }
            }
        }

        if (isCurrentUser == true) {
            OutlinedButton(
                onClick = {
                    val userId = post.userId
                    if (!userId.isNullOrBlank()) {
                        navController.navigate(DestinationScreen.Chat.createRoute(userId))
                        if (!post.postId.isNullOrBlank()) {
                            navController.currentBackStackEntry?.savedStateHandle?.set("pendingPost", post)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent),
                elevation = ButtonDefaults.elevation(
                    defaultElevation = 0.dp, pressedElevation = 0.dp, disabledElevation = 0.dp
                ),
                shape = RoundedCornerShape(10)
            ) {
                Text(
                    text = stringResource(R.string.openChat),
                    color = MaterialTheme.colors.onSecondary
                )
            }
        }

    }
}

@Composable
fun SideSettingsDropdown(
    navController: NavController,
    postVm: PostViewModel,
    post: PostData
) {
    val items = listOf(
        stringResource(R.string.edit), stringResource(R.string.delete)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentSize(Alignment.TopEnd)
            .absolutePadding(top = 45.dp, right = 20.dp)
    ) {
        DropdownMenu(
            expanded = showSideSettings.value,
            onDismissRequest = { showSideSettings.value = false },
            modifier = Modifier
                .width(140.dp)
                .background(
                    MaterialTheme.colors.secondary
                )
        ) {
            items.forEachIndexed { index, s ->
                DropdownMenuItem(onClick = {
                    showSideSettings.value = false
                    if (index == 0) {
                        navController.currentBackStackEntry?.savedStateHandle?.set("post", post)
                        navController.navigate(DestinationScreen.EditPost.route)
                    } else {
                        navController.popBackStack()
                        postVm.deletePost(post)
                    }
                }) {
                    Text(text = s, color = MaterialTheme.colors.onSecondary)
                    if (index < 3) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}
