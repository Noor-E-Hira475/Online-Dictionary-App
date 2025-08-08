package com.example.dictionaryapp.extensions

import android.content.Context
import android.media.MediaPlayer
import android.widget.Toast

// Keep a reference to the current MediaPlayer
private var currentMediaPlayer: MediaPlayer? = null

fun Context.playAudio(url: String) {
    // Release previous player if any
    currentMediaPlayer?.release()
    currentMediaPlayer = null

    try {
        val finalUrl = if (url.startsWith("//")) "https:$url" else url
        currentMediaPlayer = MediaPlayer().apply {
            setDataSource(finalUrl)
            prepare()
            start()
            setOnCompletionListener {
                release()
                currentMediaPlayer = null
            }
        }
    } catch (e: Exception) {
        Toast.makeText(this, "Audio not available", Toast.LENGTH_SHORT).show()
    }
}
