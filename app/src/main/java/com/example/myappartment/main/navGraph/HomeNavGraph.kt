package com.example.myappartment.main.navGraph

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myappartment.DestinationScreen
import com.example.myappartment.Graph
import com.example.myappartment.main.screens.AddNewPost
import com.example.myappartment.main.screens.ChatsListScreen
import com.example.myappartment.main.screens.ChatScreen
import com.example.myappartment.main.screens.ChatDraftViewModel
import com.example.myappartment.main.screens.SinglePostScreen
import com.example.myappartment.data.PostData
import com.example.myappartment.main.screens.FeedScreen
import com.example.myappartment.main.screens.ProfileScreen
import com.example.myappartment.main.screens.SearchScreen
import com.example.myappartment.viewModel.CityViewModel
import com.example.myappartment.viewModel.PostViewModel
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun HomeNavGraph(navController: NavController, vm: UserViewModel, citiesVm: CityViewModel, postVm: PostViewModel) {
    NavHost(
        navController as NavHostController,
        route = Graph.HOME,
        startDestination = DestinationScreen.Feed.route
    ) {
        composable(DestinationScreen.Feed.route) {
            FeedScreen(navController = navController, vm = vm, postVm = postVm)
        }
        composable(DestinationScreen.Search.route) {
            SearchScreen(navController = navController, vm = vm, citiesVm = citiesVm, postVm = postVm)
        }
        composable(DestinationScreen.Chats.route) {
            ChatsListScreen(navController = navController, vm = vm)
        }
        composable(DestinationScreen.Chat.route) { entry ->
            entry.arguments?.getString("userId")?.let { userId ->
                ChatScreen(navController, vm, userId, entry.savedStateHandle, viewModel<ChatDraftViewModel>(viewModelStoreOwner = entry))
            }
        }
        composable(DestinationScreen.SharedPost.route) { entry ->
            entry.arguments?.getString("postId")?.let { postId ->
                SinglePostScreen(navController, vm, postVm, PostData(postId = postId))
            }
        }
        composable(DestinationScreen.AddPost.route) { navBackStackEntry ->
            val imageUri = navBackStackEntry.arguments?.getString("imageUri")
            imageUri?.let {
                AddNewPost(navController = navController, vm = vm, postVm = postVm, imageUri = it, post = null)
            }
        }
        composable(DestinationScreen.Profile.route) {
            ProfileScreen(navController = navController, vm = vm, postVm = postVm)
        }
        detailsNavGraph(navController, vm, postVm)
        filterNavGraph(navController, vm, postVm)
        profileNavGraph(navController, vm)
    }
}