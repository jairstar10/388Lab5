package com.codepath.campgrounds

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class CampgroundResponse(
    @SerialName("data")
    val data: List<Campground>?
) : Parcelable

@Parcelize
@Serializable
data class Campground(
    @SerialName("name")
    val name: String?,
    @SerialName("description")
    val description: String?,
    @SerialName("latLong")
    val latLong: String?,
    @SerialName("images")
    val images: List<CampgroundImage>?
) : Parcelable {
    val imageUrl: String
        get() = images?.firstOrNull { !it.url.isNullOrEmpty() }?.url ?: ""
}

@Parcelize
@Serializable
data class CampgroundImage(
    @SerialName("url")
    val url: String?,
    @SerialName("title")
    val title: String?
) : Parcelable
