package com.example.globaltechsheets

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object GoogleSheetsHelper {
    // PLACEHOLDER: The user should provide their Google Apps Script deployment URL
    private const val BASE_URL =
        "https://script.google.com/macros/s/AKfycbwm2VogxufA2XA6oWWiUi0KHqhLGFsH2YRzDw_ZID5yEBgrTuaHSaj1YGs6k_j7gQRlRg/exec/"

    val service: GoogleSheetsService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GoogleSheetsService::class.java)
    }
}
