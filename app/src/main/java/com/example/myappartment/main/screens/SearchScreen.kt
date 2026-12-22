package com.example.myappartment.main.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myappartment.Graph
import com.example.myappartment.R
import com.example.myappartment.main.common.*
import com.example.myappartment.repositories.ListingLogic
import com.example.myappartment.viewModel.CityViewModel
import com.example.myappartment.viewModel.PostViewModel
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun SearchScreen(navController: NavController, vm: UserViewModel, citiesVm: CityViewModel, postVm: PostViewModel) {
    var searchTerm by rememberSaveable { mutableStateOf("") }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var isFiltering by rememberSaveable { mutableStateOf(false) }
    
    val searchedPosts = postVm.searchPosts.value
    val searchedPostsLoading = postVm.searchedPostsProgress.value
    val filteredPosts = postVm.filterPosts.value
    val filteredPostsLoading = postVm.filterPostsLoading.value
    val cities = citiesVm.cities.value
    
    val postsToDisplay = if (isFiltering) filteredPosts else searchedPosts
    val isLoading = if (isFiltering) filteredPostsLoading else searchedPostsLoading

    Column(modifier = Modifier.fillMaxHeight()) {
        SearchBar(searchTerm, { searchTerm = it }, { postVm.searchPosts(searchTerm); isFiltering = false })
        
        Button(
            onClick = { showFilters = !showFilters },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(8.dp)
        ) {
            Text(stringResource(if (showFilters) R.string.hideFilters else R.string.showFilters))
        }

        if (showFilters) {
            FilterPanel(
                postVm = postVm, 
                modifier = Modifier.padding(8.dp),
                onFilterApplied = { isFiltering = true }
            )
        }

        CitiesList(
            vm = vm,
            isContextLoading = false,
            citiesLoading = false,
            cities = cities,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) { city ->
            postVm.getPostsByCity(city.name)
            navController.currentBackStackEntry?.savedStateHandle?.set("city", city)
            navController.navigate(Graph.FILTER)
        }
        PostList(
            vm = vm,
            isContextLoading = false,
            postsLoading = isLoading,
            posts = postsToDisplay,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp),
            noPostsMessage = stringResource(R.string.searchApartments)
        ) { post ->
            vm.getUserById(post.userId)
            navController.currentBackStackEntry?.savedStateHandle?.set("post", post)
            navController.navigate(Graph.DETAILS)
        }
    }
}

@Composable
fun FilterPanel(postVm: PostViewModel, modifier: Modifier = Modifier, onFilterApplied: () -> Unit = {}) {
    var minPrice by rememberSaveable { mutableStateOf("") }
    var maxPrice by rememberSaveable { mutableStateOf("") }
    var minRooms by rememberSaveable { mutableStateOf("") }
    var maxRooms by rememberSaveable { mutableStateOf("") }
    var furnished by rememberSaveable { mutableStateOf(false) }
    var petFriendly by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, MaterialTheme.shapes.medium),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.filters), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(
                    value = minPrice,
                    onValueChange = { minPrice = it },
                    label = { Text(stringResource(R.string.minPrice)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                TextField(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    label = { Text(stringResource(R.string.maxPrice)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(
                    value = minRooms,
                    onValueChange = { minRooms = it },
                    label = { Text(stringResource(R.string.minRooms)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                TextField(
                    value = maxRooms,
                    onValueChange = { maxRooms = it },
                    label = { Text(stringResource(R.string.maxRooms)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.furnished))
                Checkbox(checked = furnished, onCheckedChange = { furnished = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.petFriendly))
                Checkbox(checked = petFriendly, onCheckedChange = { petFriendly = it })
            }

            Button(
                onClick = {
                    val filters = ListingLogic.filtersFromForm(
                        minPrice, maxPrice, minRooms, maxRooms, furnished, petFriendly
                    )
                    postVm.filterPosts(
                        minPrice = filters.minPrice,
                        maxPrice = filters.maxPrice,
                        minRooms = filters.minRooms,
                        maxRooms = filters.maxRooms,
                        furnished = filters.furnished,
                        petFriendly = filters.petFriendly
                    )
                    onFilterApplied()
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp)
            ) {
                Text(stringResource(R.string.applyFilters))
            }
        }
    }
}

@Composable
fun SearchBar(searchTerm: String, onSearchChange: (String) -> Unit, onSearch: () -> Unit) {
    val focusManager = LocalFocusManager.current

    TextField(
        value = searchTerm,
        onValueChange = onSearchChange,
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, CircleShape),
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
                focusManager.clearFocus()
            }
        ),
        maxLines = 1,
        singleLine = true,
        colors = TextFieldDefaults.textFieldColors(
            backgroundColor = Color.Transparent,
            textColor = MaterialTheme.colors.onSecondary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        trailingIcon = {
            IconButton(onClick = {
                onSearch()
                focusManager.clearFocus()
            }) {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            }
        }
    )
}
