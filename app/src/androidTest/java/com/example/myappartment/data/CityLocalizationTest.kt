package com.example.myappartment.data

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CityLocalizationTest {
    @Test
    fun cityNamesFollowAppResourceLanguage() {
        val macedonian = listOf(
            "Берово", "Битола", "Богданци", "Валандово", "Велес", "Виница",
            "Гевгелија", "Гостивар", "Дебар", "Делчево", "Демир Капија", "Демир Хисар",
            "Кавадарци", "Кичево", "Кочани", "Кратово", "Крива Паланка", "Крушево",
            "Куманово", "Македонски Брод", "Македонска Каменица", "Неготино", "Охрид",
            "Пехчево", "Прилеп", "Пробиштип", "Радовиш", "Ресен", "Свети Николе",
            "Скопје", "Струга", "Струмица", "Тетово", "Штип"
        )
        assertEquals(macedonian, labelsForLanguage("mk"))
        assertEquals(CityCatalog.cities.map { it.latin }, labelsForLanguage("en"))
    }

    private fun labelsForLanguage(language: String): List<String> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(language))
        val resources = context.createConfigurationContext(configuration).resources
        return CityCatalog.cities.map { resources.getString(it.nameResource) }
    }
}
