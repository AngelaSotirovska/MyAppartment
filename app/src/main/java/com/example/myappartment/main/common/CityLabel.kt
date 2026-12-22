package com.example.myappartment.main.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.myappartment.data.CityCatalog

@Composable
fun cityLabel(name: String?): String {
    val city = CityCatalog.find(name)
    return if (city != null) stringResource(city.nameResource) else name.orEmpty()
}
