package com.example.myappartment.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CityCatalogTest {
    @Test
    fun citiesMatchRequestedOrder() {
        assertEquals(
            listOf(
                "Berovo", "Bitola", "Bogdanci", "Valandovo", "Veles", "Vinica",
                "Gevgelija", "Gostivar", "Debar", "Delchevo", "Demir Kapija", "Demir Hisar",
                "Kavadarci", "Kichevo", "Kochani", "Kratovo", "Kriva Palanka", "Krushevo",
                "Kumanovo", "Makedonski Brod", "Makedonska Kamenica", "Negotino", "Ohrid",
                "Pehchevo", "Prilep", "Probishtip", "Radovish", "Resen", "Sveti Nikole",
                "Skopje", "Struga", "Strumica", "Tetovo", "Shtip"
            ),
            CityCatalog.cities.map { it.latin }
        )
        assertEquals(CityCatalog.cities.size, CityCatalog.cities.map { it.latin }.distinct().size)
        assertEquals(CityCatalog.cities.size, CityCatalog.cities.map { it.nameResource }.distinct().size)
    }

    @Test
    fun cityLookupPreservesLegacyCityValues() {
        assertEquals("Skopje", CityCatalog.find("Skopje")?.latin)
        assertNull(CityCatalog.find("Unknown"))
        assertNull(CityCatalog.find(null))
    }
}
