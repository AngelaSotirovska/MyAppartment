package com.example.myappartment.main.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myappartment.DestinationScreen
import com.example.myappartment.R
import com.example.myappartment.main.navGraph.BottomBarScreen
import com.example.myappartment.main.navGraph.HomeNavGraph
import com.example.myappartment.navigateTo
import com.example.myappartment.viewModel.CityViewModel
import com.example.myappartment.viewModel.PostViewModel
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun MainScreen(navController: NavHostController = rememberNavController(), vm: UserViewModel, cityVm: CityViewModel, postVm: PostViewModel) {
    LaunchedEffect(Unit) {
        vm.listenForAllConversations()
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, vm = vm) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .statusBarsPadding()
        ) {
            HomeNavGraph(navController = navController, vm = vm, citiesVm = cityVm, postVm = postVm)
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController, vm: UserViewModel) {
    val unreadCount by vm.unreadCount
    val screens = listOf(
        BottomBarScreen.Feed,
        BottomBarScreen.Search,
        BottomBarScreen.Chats,
        BottomBarScreen.Add,
        BottomBarScreen.Profile,
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomBarDestination = screens.any { it.route.route == currentDestination?.route }
    if (bottomBarDestination && currentDestination?.route != DestinationScreen.AddPost.route) {
        BottomNavigation(
            modifier = Modifier.navigationBarsPadding()
        ) {
            screens.forEach { screen -> 
                AddItem(
                    screen = screen,
                    currentDestination = currentDestination,
                    navController = navController,
                    unreadCount = unreadCount
                )
            }
        }
    }
}

@Composable
fun RowScope.AddItem(
    screen: BottomBarScreen,
    currentDestination: NavDestination?,
    navController: NavHostController,
    unreadCount: Int
) {
    val newPostImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ){uri ->
        uri?.let{
            val encoded = Uri.encode(it.toString())
            val route = DestinationScreen.AddPost.createRoute(encoded)
            navController.navigate(route)
        }
    }
    BottomNavigationItem(
        label = {
            Text(
                text = stringResource(screen.titleRes),
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.caption.copy(fontSize = 12.sp, lineHeight = 12.sp)
            )
        },
        icon = {
            Box {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = stringResource(R.string.navigationIcon)
                )
                if (screen == BottomBarScreen.Chats && unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .background(Color.Red, shape = CircleShape)
                    )
                }
            }
        },
        selected = currentDestination?.hierarchy?.any {
                it.route == screen.route.route
        } == true,
        unselectedContentColor = LocalContentColor.current.copy(alpha = ContentAlpha.disabled),
        onClick = {
            if (screen == BottomBarScreen.Add) {
                newPostImageLauncher.launch("image/*")
            } else{
                navigateTo(navController, screen.route)
            }
        }
    )
}