package com.example.dictionaryapp.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import android.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dictionaryapp.api.DictionaryApiHelper
import com.example.dictionaryapp.adapter.WordDetailsAdapter
import com.example.dictionaryapp.model.WordModel
import com.example.dictionaryapp.uiHelper.WordUiHelper
import com.example.dictionaryapp.databinding.ActivityMainBinding
import com.example.dictionaryapp.extensions.showToast
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val apiHelper = DictionaryApiHelper()
    private lateinit var uiHelper: WordUiHelper
    private lateinit var detailsAdapter: WordDetailsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initBinding()
        uiHelper = WordUiHelper(binding.includeCard)
        setupToolbar()
        setupRecycler()
        initSearchBar()
        hideInitialViews()
        handleSharedText(intent)
    }
    private fun initBinding() {
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.includeToolbar.customToolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    private fun setupRecycler() {
        // start with empty adapter
        detailsAdapter = WordDetailsAdapter(emptyList())
        binding.rvDetails.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = detailsAdapter
            visibility = View.GONE
        }
    }

    private fun initSearchBar() {
        binding.searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { searchWord(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = true
        })
    }

    private fun hideInitialViews() {
        binding.includeCard.root.visibility = View.GONE
        binding.rvDetails.visibility = View.GONE
        binding.progressBar.visibility = View.GONE
    }

    private fun showLoading() {
        runOnUiThread {
            binding.progressBar.visibility = View.VISIBLE
            binding.includeCard.root.visibility = View.GONE
            binding.rvDetails.visibility = View.GONE
        }
    }

    private fun hideLoading() {
        runOnUiThread {
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun searchWord(word: String) {
        showLoading()

        lifecycleScope.launch {
            try {
                apiHelper.getWordMeaning(
                    word,
                    onStart = { /* already handled by showLoading */ },
                    onSuccess = { wordModel ->
                        hideLoading()
                        if (wordModel.meanings.isNotEmpty()) {
                            displayWord(wordModel)
                        } else {
                            showToast("No results for \"$word\"")
                        }
                    },
                    onError = { message ->
                        hideLoading()
                        showToast(message)
                    },
                    onNetworkError = { message ->
                        hideLoading()
                        showToast(message)
                    }
                )
            } catch (e: Exception) {
                hideLoading()
                showToast("Unexpected error: ${e.message}")
            }
        }
    }


    private fun displayWord(wordModel: WordModel) {
        // show top card (word + audio)
        binding.includeCard.root.visibility = View.VISIBLE
        uiHelper.bindWord(wordModel)

        detailsAdapter = WordDetailsAdapter(wordModel.meanings)
        binding.rvDetails.adapter = detailsAdapter
        binding.rvDetails.visibility = View.VISIBLE

    }

    private fun handleSharedText(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrEmpty()) {
                // Directly set to search bar
                binding.searchBar.setQuery(sharedText, false)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
