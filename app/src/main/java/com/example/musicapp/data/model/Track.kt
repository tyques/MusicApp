package com.example.musicapp.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Track(
    val id: Long,
    val title: String,
    @SerializedName("artist") val artistObj: Artist?,
    @SerializedName("album") val albumObj: Album?,
    @SerializedName("preview") val previewUrl: String?,
    val duration: Int,
    @SerializedName("md5_image") val imageHash: String? = null
) : Parcelable {
    val artistName: String get() = artistObj?.name ?: "Unknown Artist"
    val coverUrl: String get() = albumObj?.coverUrl ?: "https://e-cdns-images.dzcdn.net/images/cover/$imageHash/250x250-000000-80-0-0.jpg"
}

@Parcelize
data class Artist(val name: String) : Parcelable

@Parcelize
data class Album(@SerializedName("cover_medium") val coverUrl: String) : Parcelable

data class DeezerResponse(val data: List<Track>)