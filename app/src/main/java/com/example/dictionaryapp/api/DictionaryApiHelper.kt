package com.example.dictionaryapp.api

import com.example.dictionaryapp.model.WordModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.Response

class DictionaryApiHelper {

    suspend fun getWordMeaning(
        word: String,
        onStart: () -> Unit,
        onSuccess: (WordModel) -> Unit,
        onError: (String) -> Unit,
        onNetworkError: (String) -> Unit
    ) {
        onStart()
        try {
            val response = fetchWordFromApi(word)
            processResponse(response, onSuccess, onError)
        } catch (e: Exception) {
            handleException(e, onError, onNetworkError)
        }
    }


//      Makes the API request on the IO dispatcher.
    private suspend fun fetchWordFromApi(word: String): Response<List<WordModel>> {
        return withContext(Dispatchers.IO) {
            RetrofitInstance.api.getWord(word)
        }
    }


//      Handles the Retrofit response.
    private fun processResponse(
    response: Response<List<WordModel>>,
    onSuccess: (WordModel) -> Unit,
    onError: (String) -> Unit
    ) {
        if (response.isSuccessful && !response.body().isNullOrEmpty()) {
            val wordModel = response.body()!![0]
            onSuccess(wordModel)
        } else {
            onError("Word Not Found")
        }
    }


//     Handles exceptions (network vs. other errors).
    private fun handleException(
        e: Exception,
        onError: (String) -> Unit,
        onNetworkError: (String) -> Unit
    ) {
        when (e) {
            is UnknownHostException -> onNetworkError("No Internet Connection")
            is SocketTimeoutException -> onNetworkError("Connection Timeout")
            is ConnectException -> onNetworkError("Failed to connect to server")
            else -> onError(e.message ?: "Unknown error")
        }
    }
}
