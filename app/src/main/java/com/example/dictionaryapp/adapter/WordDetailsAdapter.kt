package com.example.dictionaryapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dictionaryapp.model.Definition
import com.example.dictionaryapp.model.Meaning
import com.example.dictionaryapp.databinding.ItemWordDetailsBinding
import com.example.dictionaryapp.extensions.setTextOrHide

class WordDetailsAdapter(
    private val meanings: List<Meaning>
) : RecyclerView.Adapter<WordDetailsAdapter.WordViewHolder>() {

    // Flatten meanings → definitions (so each row = one definition)
    private val allDefinitions: List<Triple<Meaning,String, Definition>> = meanings.flatMap { meaning ->
        meaning.definitions.map { definition -> Triple(meaning, meaning.partOfSpeech, definition) }
    }

    private val allSynonyms: String = meanings.flatMap { it.synonyms ?: emptyList() }
        .distinct()
        .joinToString(", ")

    private val allAntonyms: String = meanings.flatMap { it.antonyms ?: emptyList() }
        .distinct()
        .joinToString(", ")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val binding = ItemWordDetailsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val (meaning, partOfSpeech, definition) = allDefinitions[position]
        holder.bind(partOfSpeech, definition, allSynonyms, allAntonyms)
    }

    override fun getItemCount(): Int = allDefinitions.size

    class WordViewHolder(private val binding: ItemWordDetailsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(partOfSpeech: String, definition: Definition, synonyms: String, antonyms: String) {
            binding.tvPartOfSpeech.text = partOfSpeech
            binding.tvDefinition.text = definition.definition
            binding.tvExample.setTextOrHide(binding.tvExampleTitle, definition.example)
            binding.tvSynonyms.setTextOrHide(binding.tvSynonymsTitle, synonyms)
            binding.tvAntonyms.setTextOrHide(binding.tvAntonymsTitle, antonyms)


            // Share button (Implicit Intent)
            binding.ivShare.setOnClickListener {
                val context = binding.root.context

                val shareText = buildString {
                    appendLine("Word Details")
                    appendLine("Part of Speech: $partOfSpeech")
                    appendLine("Definition: ${definition.definition}")
                    appendLine("Example: ${definition.example ?: "—"}")
                    appendLine("Synonyms: ${if (synonyms.isBlank()) "—" else synonyms}")
                    appendLine("Antonyms: ${if (antonyms.isBlank()) "—" else antonyms}")
                }

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Word Meaning")
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }

                context.startActivity(
                    Intent.createChooser(shareIntent, "Share via")
                )
            }
        }
    }
}
