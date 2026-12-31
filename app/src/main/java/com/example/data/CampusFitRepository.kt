package com.example.data

import android.content.Context
import android.content.SharedPreferences

interface CampusFitRepository {
    fun load(): CampusFitData
    fun save(data: CampusFitData)
}

class SharedPreferencesCampusFitRepository(
    context: Context,
    prefsName: String = PREFS_NAME
) : CampusFitRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    override fun load(): CampusFitData {
        val raw = prefs.getString(KEY_DATA_JSON, null)
        return CampusFitJsonCodec.decode(raw)
    }

    override fun save(data: CampusFitData) {
        val encoded = CampusFitJsonCodec.encode(data)
        prefs.edit().putString(KEY_DATA_JSON, encoded).apply()
    }

    companion object {
        const val PREFS_NAME = "campus_fit_prefs"
        const val KEY_DATA_JSON = "campus_fit_data_json"
    }
}
