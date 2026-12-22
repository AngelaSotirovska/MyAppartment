package com.example.myappartment.repositories

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.myappartment.Event
import com.example.myappartment.data.CityCatalog
import com.example.myappartment.data.CityData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CityRepository @Inject constructor() : ViewModel() {
    val popupNotification = mutableStateOf<Event<String>?>(null)
    val cities = mutableStateOf(CityCatalog.cities.map { CityData(cityId = it.latin, name = it.latin) })
    val citiesLoading = mutableStateOf(false)

    fun getAllCities() {
        cities.value = CityCatalog.cities.map { CityData(cityId = it.latin, name = it.latin) }
    }
}