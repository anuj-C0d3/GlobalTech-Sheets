package com.example.globaltechsheets

import android.content.Intent
import android.os.Bundle
import android.widget.SearchView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.globaltechsheets.databinding.ActivityOzoneDataBinding
import com.google.android.material.chip.Chip
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OzoneData : AppCompatActivity() {
    private lateinit var binding: ActivityOzoneDataBinding
    private lateinit var datalist: ArrayList<Jobsheetdata>
    private lateinit var adapter: Adapterclass
    private var allDataList: List<Jobsheetdata> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOzoneDataBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()

        datalist = java.util.ArrayList()
        val rv = binding.recyclerView
        rv.layoutManager = LinearLayoutManager(this)
        adapter = Adapterclass(this, datalist)
        rv.adapter = adapter

        binding.aDDjob.setOnClickListener {
            val intent = Intent(this, OzoneJobsheet::class.java)
            intent.putExtra("selectedSheetName", adapter.selectedSheetName)
            startActivity(intent)
        }

        setUpSearch()
        fetchSubsheets()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun fetchSubsheets() {
        GoogleSheetsHelper.service.getSubsheets().enqueue(object : Callback<List<String>> {
            override fun onResponse(call: Call<List<String>>, response: Response<List<String>>) {
                if (response.isSuccessful) {
                    val subsheets = response.body() ?: emptyList()
                    createChips(subsheets)
                    if (subsheets.isNotEmpty()) {
                        val firstSheet = subsheets[0]
                        adapter.selectedSheetName = firstSheet
                        fetchData(firstSheet) // Fetch first sheet by default
                    }
                }
            }

            override fun onFailure(call: Call<List<String>>, t: Throwable) {
                Toast.makeText(this@OzoneData, "Failed to fetch sheets: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun createChips(subsheets: List<String>) {
        binding.subsheetChips.removeAllViews()
        subsheets.forEach { name ->
            val chip = Chip(this)
            chip.text = name
            chip.isCheckable = true
            chip.setOnClickListener {
                adapter.selectedSheetName = name
                fetchData(name)
            }
            binding.subsheetChips.addView(chip)
        }
        if (binding.subsheetChips.childCount > 0) {
            (binding.subsheetChips.getChildAt(0) as Chip).isChecked = true
        }
    }

    private fun fetchData(sheetName: String) {
        GoogleSheetsHelper.service.getData(sheetName = sheetName).enqueue(object : Callback<List<Jobsheetdata>> {
            override fun onResponse(call: Call<List<Jobsheetdata>>, response: Response<List<Jobsheetdata>>) {
                if (response.isSuccessful) {
                    allDataList = response.body() ?: emptyList()
                    datalist.clear()
                    datalist.addAll(allDataList)
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<List<Jobsheetdata>>, t: Throwable) {
                Toast.makeText(this@OzoneData, "Failed to fetch data: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setUpSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterlist(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterlist(newText)
                return true
            }
        })
    }

    private fun filterlist(s: String?) {
        datalist.clear()
        allDataList.forEach { data ->
            if (data.customerName.contains(s.toString(), ignoreCase = true) || 
                data.requestNo.contains(s.toString(), ignoreCase = true)) {
                datalist.add(data)
            }
        }
        adapter.notifyDataSetChanged()
    }
}
