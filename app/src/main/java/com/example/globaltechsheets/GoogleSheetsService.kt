package com.example.globaltechsheets

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GoogleSheetsService {
    @GET("exec")
    fun getSubsheets(@Query("action") action: String = "getSubsheets"): Call<List<String>>

    @GET("exec")
    fun getData(@Query("action") action: String = "getData", @Query("sheetName") sheetName: String): Call<List<Jobsheetdata>>

    @POST("exec")
    fun saveData(@Body data: Jobsheetdata, @Query("action") action: String = "saveData"): Call<Void>

    @POST("exec")
    fun saveBill(@Body data: BillData, @Query("action") action: String = "saveBill"): Call<Void>
}
