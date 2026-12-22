package com.example.myappartment.main.navGraph

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Email
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.StringRes
import com.example.myappartment.DestinationScreen
import com.example.myappartment.R


sealed class BottomBarScreen(
    val route: DestinationScreen,
    @StringRes val titleRes: Int,
    val icon: ImageVector
) {
    object Feed : BottomBarScreen(
        route = DestinationScreen.Feed,
        titleRes = R.string.home,
        icon = Icons.Default.Home
    )

    object Search : BottomBarScreen(
        route = DestinationScreen.Search,
        titleRes = R.string.search,
        icon = Icons.Default.Search
    )

    object Chats : BottomBarScreen(
        route = DestinationScreen.Chats,
        titleRes = R.string.chats,
        icon = Icons.Default.Email
    )

    object Add : BottomBarScreen(
        route = DestinationScreen.AddPost,
        titleRes = R.string.newPost,
        icon = Icons.Default.Add
    )

    object Profile : BottomBarScreen(
        route = DestinationScreen.Profile,
        titleRes = R.string.account,
        icon = Icons.Default.Person
    )
}