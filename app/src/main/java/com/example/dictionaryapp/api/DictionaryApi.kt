package com.example.dictionaryapp.api

import com.example.dictionaryapp.model.WordModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface DictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun getWord(@Path("word") word: String): Response<List<WordModel>>
}