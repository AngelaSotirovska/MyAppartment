package com.example.myappartment.main.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Checkbox
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import com.example.myappartment.R
import com.example.myappartment.data.CityCatalog
import com.example.myappartment.data.PostData
import com.example.myappartment.main.common.ImageComposable
import com.example.myappartment.main.common.LineDivider
import com.example.myappartment.main.common.ProgressSpinner
import com.example.myappartment.main.common.TextField
import com.example.myappartment.main.common.cityLabel
import com.example.myappartment.viewModel.PostViewModel
import com.example.myappartment.viewModel.UserViewModel


@Composable
fun AddNewPost(
    navController: NavController,
    vm: UserViewModel,
    postVm: PostViewModel,
    imageUri: String?,
    post: PostData?
) {

    val image by remember { mutableStateOf(imageUri) }

    var title by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.title.toString())
        else
            mutableStateOf("")
    }

    var description by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.description.toString())
        else
            mutableStateOf("")
    }

    var location by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.location.toString())
        else
            mutableStateOf("")
    }

    var price by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.price.toString())
        else
            mutableStateOf("")
    }

    var rooms by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.rooms.toString())
        else
            mutableStateOf("")
    }

    var squareFootage by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.squareFootage.toString())
        else
            mutableStateOf("")
    }
    var furnished by rememberSaveable {
        if (post != null)
            mutableStateOf(post.furnished == true)
        else
            mutableStateOf(false)
    }
    var petFriendly by rememberSaveable {
        if (post != null)
            mutableStateOf(post.petFriendly == true)
        else
            mutableStateOf(false)
    }

    var expanded by remember { mutableStateOf(false) }
    var selected by rememberSaveable {
        if (post != null)
            mutableStateOf(post!!.city.toString())
        else
            mutableStateOf("")
    }
    var dropdownSize by remember { mutableStateOf(Size.Zero) }


    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown

    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current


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
            Text(
                text = stringResource(R.string.cancel),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.popBackStack() })
            Text(text = stringResource(R.string.save), fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                focusManager.clearFocus()
                if (post != null) {
                    postVm.onEditPost(
                        post!!.postId,
                        post!!.postImage,
                        title,
                        description,
                        location,
                        price,
                        rooms,
                        squareFootage,
                        selected,
                        furnished,
                        petFriendly
                    ) {
                        navController.popBackStack()
                    }
                } else {
                    postVm.onNewPost(
                        Uri.parse(imageUri),
                        title,
                        description,
                        location,
                        price,
                        rooms,
                        squareFootage,
                        selected,
                        furnished,
                        petFriendly
                    ) {
                        navController.popBackStack()
                    }
                }
            })
        }
        LineDivider()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .fillMaxWidth()
        ) {
            if (imageUri == null) {
                ImageComposable(
                    data = post!!.postImage,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 150.dp)
                )
            } else {
                Image(
                    painter = rememberImagePainter(image),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 150.dp),
                    contentScale = ContentScale.FillWidth
                )
            }
            Row(modifier = Modifier.padding(8.dp)) {
                TextField(value = title, label = stringResource(R.string.title), isForNumbers = false, onValueChange = { newValue ->
                    title = newValue
                })
            }

            Row(modifier = Modifier.padding(8.dp)) {
                OutlinedTextField(
                    readOnly = true,
                    value = cityLabel(selected),
                    enabled = false,
                    onValueChange = { selected = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .onGloballyPositioned { coordinates ->
                            dropdownSize = coordinates.size.toSize()
                        },
                    label = { Text(stringResource(R.string.city)) },
                    trailingIcon = {
                        Icon(icon, null)
                    },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        disabledTextColor = LocalContentColor.current.copy(LocalContentAlpha.current),
                        backgroundColor = Color.Transparent,
                        disabledBorderColor = MaterialTheme.colors.onSurface.copy(alpha = ContentAlpha.disabled),
                        disabledLabelColor = MaterialTheme.colors.onSurface.copy(ContentAlpha.medium),
                    )

                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .width(with(LocalDensity.current) { dropdownSize.width.toDp() })
                ) {
                    CityCatalog.cities.forEach { city ->
                        DropdownMenuItem(onClick = {
                            selected = city.latin
                            expanded = false
                        }) {
                            Text(text = cityLabel(city.latin))
                        }
                    }
                }
            }

            Row(modifier = Modifier.padding(8.dp)) {
                TextField(value = description, label = stringResource(R.string.description), isForNumbers = false, onValueChange = { newValue ->
                    description = newValue
                })
            }

            Row(modifier = Modifier.padding(8.dp)) {
                TextField(value = location, label = stringResource(R.string.location), isForNumbers = false, onValueChange = { newValue ->
                    location = newValue
                })
            }

            Row(modifier = Modifier.padding(8.dp)) {
                TextField(value = price, label = stringResource(R.string.price), isForNumbers = true, onValueChange = { newValue ->
                    price = newValue
                })
            }

            Row(modifier = Modifier.padding(8.dp)) {
                TextField(value = rooms, label = stringResource(R.string.rooms), isForNumbers = true, onValueChange = { newValue ->
                    rooms = newValue
                })
            }

            Row(modifier = Modifier.padding(8.dp)) {
                TextField(value = squareFootage, label = stringResource(R.string.squareFootage), isForNumbers = true, onValueChange = { newValue ->
                    squareFootage = newValue
                })
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.furnished), modifier = Modifier.weight(1f))
                Checkbox(checked = furnished, onCheckedChange = { furnished = it })
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.petFriendly), modifier = Modifier.weight(1f))
                Checkbox(checked = petFriendly, onCheckedChange = { petFriendly = it })
            }
        }
    }
    val inProgress = vm.inProgress.value
    if (inProgress)
        ProgressSpinner()
}
