package com.example.myappartment.authentication.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.graphics.Color
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myappartment.*
import com.example.myappartment.R
import com.example.myappartment.main.common.ProgressSpinner
import com.example.myappartment.main.common.UserImageCard
import com.example.myappartment.viewModel.UserViewModel

@Composable
fun EditProfileScreen(navController: NavController, vm: UserViewModel) {
    val activity = LocalActivity.current
    val isLoading = vm.inProgress.value
    if (isLoading)
        ProgressSpinner()
    else {
        val userData = vm.userData.value
        var name by rememberSaveable { mutableStateOf(userData?.name ?: "") }
        var lastname by rememberSaveable { mutableStateOf(userData?.lastName ?: "") }
        var username by rememberSaveable { mutableStateOf(userData?.username ?: "") }
        var contact by rememberSaveable { mutableStateOf(userData?.contactNumber ?: "") }
        EditProfileContent(
            vm = vm,
            name = name,
            lastname = lastname,
            username = username,
            contact = contact,
            onNameChange = { name = it },
            onLastnameChange = { lastname = it },
            onUsernameChange = { username = it },
            onContactChange = { contact = it },
            onSave = {
                vm.updateProfileData(name, username, lastname, contact)
                navigateTo(navController = navController, DestinationScreen.Profile)
            },
            onBack = { navigateTo(navController = navController, DestinationScreen.Profile) },
            onLogOut = {
                vm.logOut()
                activity?.finish()
                val restoreIntent = Intent(activity, MainActivity::class.java)
                restoreIntent.putExtra("restore", true)
                activity?.startActivity(restoreIntent)
            }
        )
    }
}

@Composable
fun EditProfileContent(
    vm: UserViewModel,
    name: String,
    lastname: String,
    username: String,
    contact: String,
    onNameChange: (String) -> Unit,
    onLastnameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onLogOut: () -> Unit
) {
    val scrollState = rememberScrollState()
    val imageUrl = vm.userData.value?.imageUrl
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(
                    text = stringResource(R.string.back),
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = stringResource(R.string.editProfile),
                style = MaterialTheme.typography.h6,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = onSave) {
                Text(
                    text = stringResource(R.string.save),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp,
                backgroundColor = MaterialTheme.colors.background,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colors.onSecondary.copy(alpha = 0.12f)
                )
            ) {
                EditProfileImage(imageUrl = imageUrl, vm = vm)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp,
                backgroundColor = MaterialTheme.colors.background
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProfileInputField(
                        value = name,
                        label = stringResource(R.string.name),
                        onValueChange = onNameChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileInputField(
                        value = lastname,
                        label = stringResource(R.string.lastName),
                        onValueChange = onLastnameChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileInputField(
                        value = username,
                        label = stringResource(R.string.username),
                        onValueChange = onUsernameChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileInputField(
                        value = contact,
                        label = stringResource(R.string.contactInformation),
                        onValueChange = onContactChange,
                        isForNumbers = true
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp,
                backgroundColor = MaterialTheme.colors.background
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = stringResource(R.string.darkMode), fontWeight = FontWeight.Medium)
                    Switch(
                        checked = ThemeState.darkModeState.value,
                        onCheckedChange = { vm.changeMode(!ThemeState.darkModeState.value) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colors.primary,
                            uncheckedThumbColor = Color.DarkGray,
                            checkedTrackColor = MaterialTheme.colors.primary,
                            uncheckedTrackColor = Color.DarkGray,
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onLogOut.invoke()
                    ThemeState.darkModeState.value = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colors.error)
            ) {
                Text(
                    text = stringResource(R.string.logOut),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = MaterialTheme.colors.primary,
                    contentColor = Color.Black
                )
            ) {
                Text(text = stringResource(R.string.save), fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }

}

@Composable
fun EditProfileImage(imageUrl: String?, vm: UserViewModel) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            vm.uploadProfileImage(uri)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 20.dp, horizontal = 8.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UserImageCard(
                userImage = imageUrl,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .size(96.dp)
            )
            TextButton(onClick = { launcher.launch("image/*") }) {
                Text(
                    text = stringResource(R.string.changeProfilePicture),
                    fontWeight = FontWeight.Medium
                )
            }
        }
        val isLoading = vm.inProgress.value
        if (isLoading)
            ProgressSpinner()
    }
}

@Composable
private fun ProfileInputField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    isForNumbers: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(text = label) },
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = if (isForNumbers) KeyboardType.Number else KeyboardType.Text
        ),
        colors = TextFieldDefaults.outlinedTextFieldColors(
            textColor = MaterialTheme.colors.onSecondary,
            focusedBorderColor = MaterialTheme.colors.primary,
            unfocusedBorderColor = MaterialTheme.colors.onSecondary.copy(alpha = 0.35f),
            cursorColor = MaterialTheme.colors.primary,
            backgroundColor = Transparent
        )
    )
}