package com.example.globaltechsheets

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object GoogleSheetsHelper {
    // PLACEHOLDER: The user should provide their Google Apps Script deployment URL
    private const val BASE_URL =
        "https://script.google.com/macros/s/AKfycbz1fxMDVfQZzeZ-uS9nyga_9MnFGkuJwf9p6zRYdoQ-YEgK8USCenq8uOafNxne5WHg8w/exec/"

    val service: GoogleSheetsService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GoogleSheetsService::class.java)
    }
}
