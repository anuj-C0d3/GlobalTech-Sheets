package com.example.globaltechsheets

data class BillData(
    val comNo: String,
    val date: String,
    val customerName: String,
    val mobileNumber: String,
    val productGroup: String,
    val productName: String,
    val quantity: Int,
    val serviceInstallation: String,
    val closedCancel: String,
    val collectedAmount: String,
    val localOutstation: String,
    val city:String,
    val amount: Double,
    val expense: Double,
    val total: Double,
    val remark: String,
    val targetSheetName: String // selectedSubsheetName + " Bill"
)
