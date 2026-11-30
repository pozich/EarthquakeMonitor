package com.poz.earthquakemonitor.data.model

data class Earthquake(
    val id: String,
    val magnitude: Double?,
    val magType: String?,
    val place: String,
    val timeMillis: Long,
    val updatedMillis: Long?,
    val latitude: Double,
    val longitude: Double,
    val depthKm: Double,
    val url: String?,
    val title: String,
    val tsunami: Boolean,
    val felt: Int?,
    val significance: Int?,
    val alert: String?,
)

enum class DateRange(val days: Int, val label: String) {
    DAY(1, "Сутки"),
    WEEK(7, "Неделя"),
    MONTH(30, "Месяц"),
}

enum class DistanceUnit(val label: String) {
    KM("км"),
    MI("мили");

    fun format(km: Double): String = when (this) {
        KM -> "%.1f км".format(km)
        MI -> "%.1f mi".format(km * 0.621371)
    }
}
