package com.poz.earthquakemonitor.data.remote.dto

// GeoJSON-ответ USGS: https://earthquake.usgs.gov/fdsnws/event/1/
data class FeatureCollectionDto(
    val metadata: MetadataDto?,
    val features: List<FeatureDto> = emptyList(),
)

data class MetadataDto(
    val generated: Long?,
    val count: Int?,
    val title: String?,
)

data class FeatureDto(
    val id: String,
    val properties: PropertiesDto,
    val geometry: GeometryDto?,
)

data class PropertiesDto(
    val mag: Double?,
    val place: String?,
    val time: Long?,
    val updated: Long?,
    val url: String?,
    val felt: Int?,
    val tsunami: Int?,
    val sig: Int?,
    val magType: String?,
    val type: String?,
    val title: String?,
    val alert: String?,
    val status: String?,
)

// coordinates = [долгота, широта, глубина_км]
data class GeometryDto(
    val coordinates: List<Double> = emptyList(),
)
