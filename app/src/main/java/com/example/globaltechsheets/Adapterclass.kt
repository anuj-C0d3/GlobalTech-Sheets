package com.example.globaltechsheets

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.globaltechsheets.databinding.OzoneSheetItviewBinding
import com.google.gson.Gson


import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.RadioGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
class Adapterclass(val context: Context, val list: List<Jobsheetdata>, var selectedSheetName: String = "") : RecyclerView.Adapter<Adapterclass.ViewHolder>() {
    class ViewHolder(val binding: OzoneSheetItviewBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = OzoneSheetItviewBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]
        holder.binding.customername.text = data.customerName
        holder.binding.requestNoview.text = data.requestNo
        
        // Hiding other fields as requested
        holder.binding.itviewmobile.isVisible = false
        holder.binding.ivewAddre.isVisible = false
        holder.binding.deletejobsheet.isVisible = false

        holder.itemView.setOnClickListener {
            val intent = Intent(context, OzoneJobsheet::class.java)
            val gson = Gson()
            val jsonString = gson.toJson(data)
            intent.putExtra("jsonString", jsonString)
            context.startActivity(intent)
        }

        holder.binding.btnAddToBill.setOnClickListener {
            showAddToBillDialog(data)
        }
    }

    private fun showAddToBillDialog(data: Jobsheetdata) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_add_to_bill, null)
        val spinnerProductGroup = view.findViewById<AutoCompleteTextView>(R.id.spinnerProductGroup)
        val etQuantity = view.findViewById<TextInputEditText>(R.id.etQuantity)
        val rgStatus = view.findViewById<RadioGroup>(R.id.rgStatus)
        val etAmount = view.findViewById<TextInputEditText>(R.id.etAmount)
        val etExpense = view.findViewById<TextInputEditText>(R.id.etExpense)
        val cbJobsheet = view.findViewById<CheckBox>(R.id.cbJobsheet)
        val cbInvoice = view.findViewById<CheckBox>(R.id.cbInvoice)

        val productGroups = arrayOf("Digital Lock", "Hotel Lock", "Rim Lock", "Mortoise Lock", "Door Bell")
        val adapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, productGroups)
        spinnerProductGroup.setAdapter(adapter)

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle("Add to Bill")
            .setView(view)
            .setPositiveButton("Add") { dialog, _ ->
                val productGroup = spinnerProductGroup.text.toString()
                val quantity = etQuantity.text.toString().toIntOrNull() ?: 1
                val closedCancel = if (rgStatus.checkedRadioButtonId == R.id.rbClosed) "Closed" else "Cancel"
                val amount = etAmount.text.toString().toDoubleOrNull() ?: 0.0
                val expense = etExpense.text.toString().toDoubleOrNull() ?: 0.0

                if (amount <= 0) {
                    Toast.makeText(context, "Amount cannot be 0", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (productGroup.isEmpty()) {
                    Toast.makeText(context, "Please select a product group", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val serviceInstallation = if (!data.repair) "Installation" else "Service"
                val address2 = data.address2
                val localOutstation = if (address2.contains("Bhopal", ignoreCase = true)) "Local" else "Outstation"
                
                val billData = BillData(
                    comNo = data.requestNo,
                    date = data.date,
                    customerName = data.customerName,
                    mobileNumber = data.mobile,
                    productGroup = productGroup,
                    productName = data.productname,
                    quantity = quantity,
                    serviceInstallation = serviceInstallation,
                    closedCancel = closedCancel,
                    collectedAmount = data.serviceCharge,
                    localOutstation = localOutstation,
                    amount = amount,
                    expense = expense,
                    total = amount + expense,
                    remark = data.faultDes1,
                    targetSheetName = "$selectedSheetName Bill"
                )

                // Update inwarrenty in the jobsheet data object and sync to Google Sheets
                val updatedJobsheetData = data.copy(inwarrenty = cbInvoice.isChecked)
                updateJobsheetInSheets(updatedJobsheetData)

                saveBillToSheet(billData)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()

        val addButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        
        // Initial state
        addButton.isEnabled = cbJobsheet.isChecked
        
        cbJobsheet.setOnCheckedChangeListener { _, isChecked ->
            addButton.isEnabled = isChecked
            if (!isChecked) {
                Toast.makeText(context, "add Jobsheet to App", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateJobsheetInSheets(jobsheetData: Jobsheetdata) {
        GoogleSheetsHelper.service.saveData(jobsheetData).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                // Silently update or show a toast if needed
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(context, "Failed to update Jobsheet warranty status", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun saveBillToSheet(billData: BillData) {
        GoogleSheetsHelper.service.saveBill(billData).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(context, "Bill added successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to add bill", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(context, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
