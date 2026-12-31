package com.example.data

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_ACTIVITY_MINUTES = 1
const val MAX_ACTIVITY_MINUTES = 1440
const val WATER_STEP_ML = 250

enum class ActivityType(val storageKey: String) {
    WALKING("walking"),
    CYCLING("cycling"),
    BADMINTON("badminton"),
    GYM("gym"),
    OTHER("other");

    companion object {
        fun fromStorageKey(key: String): ActivityType =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: OTHER
    }
}

data class ActivityEntry(
    val id: String,
    val dateIso: String,
    val type: ActivityType,
    val minutes: Int,
    val createdAtMillis: Long
)

data class WaterEntry(
    val id: String,
    val dateIso: String,
    val amountMl: Int,
    val createdAtMillis: Long
)

data class CampusFitData(
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val activityEntries: List<ActivityEntry> = emptyList(),
    val waterEntries: List<WaterEntry> = emptyList()
)

enum class MinuteInputError {
    REQUIRED,
    NOT_WHOLE_NUMBER,
    OUT_OF_RANGE
}

sealed class MinuteValidationResult {
    data class Valid(val value: Int) : MinuteValidationResult()
    data class Invalid(val error: MinuteInputError) : MinuteValidationResult()
}

fun validateWholeMinutes(rawInput: String): MinuteValidationResult {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
        return MinuteValidationResult.Invalid(MinuteInputError.REQUIRED)
    }
    if (trimmed.contains('.') || trimmed.contains(',')) {
        return MinuteValidationResult.Invalid(MinuteInputError.NOT_WHOLE_NUMBER)
    }
    // Reject non-digit characters except an optional leading sign so "-5" gives OUT_OF_RANGE
    val isSignedDigits = trimmed.matches(Regex("^-?\\d+$"))
    if (!isSignedDigits) {
        return MinuteValidationResult.Invalid(MinuteInputError.NOT_WHOLE_NUMBER)
    }
    val parsed = trimmed.toLongOrNull()
        ?: return MinuteValidationResult.Invalid(MinuteInputError.OUT_OF_RANGE)
    if (parsed < MIN_ACTIVITY_MINUTES || parsed > MAX_ACTIVITY_MINUTES) {
        return MinuteValidationResult.Invalid(MinuteInputError.OUT_OF_RANGE)
    }
    return MinuteValidationResult.Valid(parsed.toInt())
}
