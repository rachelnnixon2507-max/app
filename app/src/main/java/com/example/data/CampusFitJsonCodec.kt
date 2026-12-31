package com.example.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object CampusFitJsonCodec {
    private const val SCHEMA_VERSION = 1
    private const val KEY_VERSION = "schemaVersion"
    private const val KEY_DAILY_GOAL = "dailyGoalMinutes"
    private const val KEY_ACTIVITIES = "activityEntries"
    private const val KEY_WATER = "waterEntries"

    private const val KEY_ID = "id"
    private const val KEY_DATE = "dateIso"
    private const val KEY_TYPE = "type"
    private const val KEY_MINUTES = "minutes"
    private const val KEY_AMOUNT_ML = "amountMl"
    private const val KEY_CREATED_AT = "createdAtMillis"

    fun encode(data: CampusFitData): String {
        val safeGoal = data.dailyGoalMinutes.coerceIn(MIN_ACTIVITY_MINUTES, MAX_ACTIVITY_MINUTES)
        val activitiesArray = JSONArray()
        data.activityEntries.forEach { entry ->
            activitiesArray.put(
                JSONObject().apply {
                    put(KEY_ID, entry.id)
                    put(KEY_DATE, entry.dateIso)
                    put(KEY_TYPE, entry.type.storageKey)
                    put(KEY_MINUTES, entry.minutes)
                    put(KEY_CREATED_AT, entry.createdAtMillis)
                }
            )
        }

        val waterArray = JSONArray()
        data.waterEntries.forEach { entry ->
            waterArray.put(
                JSONObject().apply {
                    put(KEY_ID, entry.id)
                    put(KEY_DATE, entry.dateIso)
                    put(KEY_AMOUNT_ML, entry.amountMl)
                    put(KEY_CREATED_AT, entry.createdAtMillis)
                }
            )
        }

        return JSONObject().apply {
            put(KEY_VERSION, SCHEMA_VERSION)
            put(KEY_DAILY_GOAL, safeGoal)
            put(KEY_ACTIVITIES, activitiesArray)
            put(KEY_WATER, waterArray)
        }.toString()
    }

    fun decode(jsonString: String?): CampusFitData {
        if (jsonString.isNullOrBlank()) return CampusFitData()
        return try {
            val root = JSONObject(jsonString)
            val rawGoal = root.optInt(KEY_DAILY_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
            val goal = if (rawGoal in MIN_ACTIVITY_MINUTES..MAX_ACTIVITY_MINUTES) {
                rawGoal
            } else {
                DEFAULT_DAILY_GOAL_MINUTES
            }

            val activities = mutableListOf<ActivityEntry>()
            val activitiesArray = root.optJSONArray(KEY_ACTIVITIES) ?: JSONArray()
            for (i in 0 until activitiesArray.length()) {
                val obj = activitiesArray.optJSONObject(i) ?: continue
                val id = obj.optString(KEY_ID)
                val dateIso = obj.optString(KEY_DATE)
                val minutes = obj.optInt(KEY_MINUTES, -1)
                if (id.isBlank() || CalendarDay.parseIso(dateIso) == null) continue
                if (minutes !in MIN_ACTIVITY_MINUTES..MAX_ACTIVITY_MINUTES) continue
                activities.add(
                    ActivityEntry(
                        id = id,
                        dateIso = dateIso,
                        type = ActivityType.fromStorageKey(obj.optString(KEY_TYPE)),
                        minutes = minutes,
                        createdAtMillis = obj.optLong(KEY_CREATED_AT, 0L)
                    )
                )
            }

            val waterEntries = mutableListOf<WaterEntry>()
            val waterArray = root.optJSONArray(KEY_WATER) ?: JSONArray()
            for (i in 0 until waterArray.length()) {
                val obj = waterArray.optJSONObject(i) ?: continue
                val id = obj.optString(KEY_ID)
                val dateIso = obj.optString(KEY_DATE)
                val amountMl = obj.optInt(KEY_AMOUNT_ML, -1)
                if (id.isBlank() || CalendarDay.parseIso(dateIso) == null) continue
                if (amountMl <= 0) continue
                waterEntries.add(
                    WaterEntry(
                        id = id,
                        dateIso = dateIso,
                        amountMl = amountMl,
                        createdAtMillis = obj.optLong(KEY_CREATED_AT, 0L)
                    )
                )
            }

            CampusFitData(
                dailyGoalMinutes = goal,
                activityEntries = activities,
                waterEntries = waterEntries
            )
        } catch (_: JSONException) {
            CampusFitData()
        }
    }
}
