package com.example.musicapp.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.musicapp.data.api.DeezerApi
import com.example.musicapp.data.model.Artist
import com.example.musicapp.data.model.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MusicRepository @Inject constructor(
    private val api: DeezerApi,
    @ApplicationContext private val context: Context
) {

    suspend fun getChartTracks(): List<Track> = withContext(Dispatchers.IO) {
        api.getChart().data
    }

    suspend fun searchApiTracks(query: String): List<Track> = withContext(Dispatchers.IO) {
        api.searchTracks(query).data
    }

    suspend fun getLocalTracks(query: String? = null): List<Track> = withContext(Dispatchers.IO) {
        val trackList = mutableListOf<Track>()
        val collection = android.os.Build.VERSION.SDK_INT.let {
            if (it >= android.os.Build.VERSION_CODES.Q) MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )

        val selection = if (!query.isNullOrEmpty()) "${MediaStore.Audio.Media.TITLE} LIKE ?" else null
        val selectionArgs = if (!query.isNullOrEmpty()) arrayOf("%$query%") else null

        context.contentResolver.query(collection, projection, selection, selectionArgs, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)
                val artist = cursor.getString(artistCol)
                val durationMs = cursor.getLong(durationCol)
                val path = cursor.getString(dataCol)

                val trackUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString()

                trackList.add(Track(
                    id = id,
                    title = title,
                    artistObj = Artist(artist),
                    albumObj = null,
                    previewUrl = path,
                    duration = (durationMs / 1000).toInt()
                ))
            }
        }
        trackList
    }
}