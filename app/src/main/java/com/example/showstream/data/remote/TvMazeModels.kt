package com.example.showstream.data.remote

import android.media.Rating
import android.net.Network
import org.intellij.lang.annotations.Language

data class ShowDto(
    val id: Int,
    val name: String? = null,
    val genres: List<String>? = null,
    val status: String? = null,
    val language: String? = null,
    val premiered: String? = null,
    val officialSite: String? = null,
    val rating: RatingDto? = null,
    val network: NetworkDto? = null,
    val webChannel: NetworkDto? = null,
    val image: ImageDto? = null,
    val summary: String? = null
)

data class RatingDto(val average: Double? = null)

data class NetworkDto(val name: String? = null)

data class ImageDto(
    val medium: String? = null,
    val original: String? = null
)