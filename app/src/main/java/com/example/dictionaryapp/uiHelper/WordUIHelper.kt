package com.example.dictionaryapp.uiHelper

import android.view.View
import androidx.core.content.ContextCompat
import com.example.dictionaryapp.R
import com.example.dictionaryapp.model.WordModel
import com.example.dictionaryapp.databinding.WordCardLayoutBinding
import com.example.dictionaryapp.extensions.playAudio
import com.example.dictionaryapp.extensions.showToast

class WordUiHelper(
    private val binding: WordCardLayoutBinding,
) {
    private var isFavorite = false

    fun bindWord(wordModel: WordModel) {
        binding.root.visibility = View.VISIBLE
        binding.tvWord.text = wordModel.word

        val audioUrl = wordModel.phonetics.firstOrNull { !it.audio.isNullOrBlank() }?.audio

        if (!audioUrl.isNullOrBlank()) {
            binding.ivAudio.visibility = View.VISIBLE
            binding.ivAudio.setOnClickListener { binding.root.context.playAudio(audioUrl) }
        } else {
            binding.ivAudio.visibility = View.GONE
        }

        setFavoriteIconColor()

        binding.ivFavorite.setOnClickListener {
            isFavorite = !isFavorite
            setFavoriteIconColor()
            val message = if (isFavorite) {
                "${wordModel.word} is now favorite"
            } else {
                "${wordModel.word} is not favorite now"
            }
            binding.root.context.showToast(message)
        }
    }

    private fun setFavoriteIconColor() {
        val colorRes = if (isFavorite) R.color.green else R.color.white
        binding.ivFavorite.setColorFilter(ContextCompat.getColor(binding.root.context, colorRes))
    }
}
