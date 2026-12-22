package com.example.myappartment.main.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myappartment.*
import com.example.myappartment.R
import com.example.myappartment.main.common.LineDivider
import com.example.myappartment.main.common.PostList
import com.example.myappartment.viewModel.PostViewModel
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun FeedScreen(navController: NavController, vm: UserViewModel, postVm: PostViewModel) {
    val allPostsLoading = postVm.allPostsProgress.value
    val allPosts = postVm.allPosts.value

    Box(modifier = Modifier.fillMaxSize(), ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .width(150.dp)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = if(ThemeState.darkModeState.value) R.drawable.iznajmi_stan_dark else R.drawable.iznajmi_stan), modifier = Modifier
                        .width(150.dp)
                        .height(150.dp), contentDescription = null
                )
            }
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(90.dp)
//                    .padding(top = 8.dp, bottom = 0.dp)
//                    .clipToBounds(),
//                contentAlignment = Alignment.Center
//            ) {
//                Image(
//                    painter = painterResource(id = if(ThemeState.darkModeState.value) R.drawable.iznajmi_stan_dark else R.drawable.iznajmi_stan), modifier = Modifier
//                        .size(90.dp),
//                    contentDescription = null
//                )
//            }
            LineDivider()
            PostList(
                vm = vm,
                isContextLoading = false,
                postsLoading = allPostsLoading,
                posts = allPosts,
                modifier = Modifier
                    .padding(1.dp)
                    .fillMaxSize(),
                noPostsMessage = stringResource(R.string.noPostsAvailable)
            ) { post ->
                vm.getUserById(post.userId)
                navController.currentBackStackEntry?.savedStateHandle?.set("post", post)
                navController.navigate(Graph.DETAILS)
            }
        }
    }
}