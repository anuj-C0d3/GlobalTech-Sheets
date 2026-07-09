package com.example.globaltechsheets

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "JobsheetTable")
data class Jobsheetdata(
    @PrimaryKey(autoGenerate = false) val requestNo: String,
    val customerName: String,
    val address1: String,
    val address2: String,
    val keypad: Boolean,
    val fingerprint: Boolean,
    val completeAssesor: Boolean,
    var inwarrenty: Boolean, // Changed to var to allow updates from Bill dialog
    val repair: Boolean,
    val service: Boolean,
    val install: Boolean,
    val date: String,
    val productname: String,
    val spareParts: String,
    val faultDes1: String,
    val faultdes2: String,
    val serviceCharge: String,
    val sparePart2: String,
    val expertName: String,
    val signature: String?, // Changed to String for Base64
    val customerSign: String?, // Changed to String for Base64
    val paymethod: Boolean,
    val mobile: String = "",
    val targetSheetName: String = "" // Added to handle dynamic sheet saving
)
