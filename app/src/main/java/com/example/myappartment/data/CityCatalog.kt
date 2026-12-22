package com.example.myappartment.data

import androidx.annotation.StringRes
import com.example.myappartment.R

data class CityName(val latin: String, @StringRes val nameResource: Int)

object CityCatalog {
    val cities = listOf(
        CityName("Berovo", R.string.city_berovo),
        CityName("Bitola", R.string.city_bitola),
        CityName("Bogdanci", R.string.city_bogdanci),
        CityName("Valandovo", R.string.city_valandovo),
        CityName("Veles", R.string.city_veles),
        CityName("Vinica", R.string.city_vinica),
        CityName("Gevgelija", R.string.city_gevgelija),
        CityName("Gostivar", R.string.city_gostivar),
        CityName("Debar", R.string.city_debar),
        CityName("Delchevo", R.string.city_delchevo),
        CityName("Demir Kapija", R.string.city_demir_kapija),
        CityName("Demir Hisar", R.string.city_demir_hisar),
        CityName("Kavadarci", R.string.city_kavadarci),
        CityName("Kichevo", R.string.city_kichevo),
        CityName("Kochani", R.string.city_kochani),
        CityName("Kratovo", R.string.city_kratovo),
        CityName("Kriva Palanka", R.string.city_kriva_palanka),
        CityName("Krushevo", R.string.city_krushevo),
        CityName("Kumanovo", R.string.city_kumanovo),
        CityName("Makedonski Brod", R.string.city_makedonski_brod),
        CityName("Makedonska Kamenica", R.string.city_makedonska_kamenica),
        CityName("Negotino", R.string.city_negotino),
        CityName("Ohrid", R.string.city_ohrid),
        CityName("Pehchevo", R.string.city_pehchevo),
        CityName("Prilep", R.string.city_prilep),
        CityName("Probishtip", R.string.city_probishtip),
        CityName("Radovish", R.string.city_radovish),
        CityName("Resen", R.string.city_resen),
        CityName("Sveti Nikole", R.string.city_sveti_nikole),
        CityName("Skopje", R.string.city_skopje),
        CityName("Struga", R.string.city_struga),
        CityName("Strumica", R.string.city_strumica),
        CityName("Tetovo", R.string.city_tetovo),
        CityName("Shtip", R.string.city_shtip)
    )

    fun find(name: String?): CityName? = cities.firstOrNull { it.latin == name }
}
