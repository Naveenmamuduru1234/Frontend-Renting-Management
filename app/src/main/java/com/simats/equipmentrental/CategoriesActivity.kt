package com.simats.equipmentrental

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoriesActivity : AppCompatActivity() {

    private lateinit var adapter: CategoryAdapter
    private var allCategories = listOf<CategoryData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager = GridLayoutManager(this, 2)
        adapter = CategoryAdapter(emptyList())
        rvCategories.adapter = adapter

        setupSearch()
        fetchCategories()
    }

    private fun setupSearch() {
        val etSearch = findViewById<EditText>(R.id.etSearchCategories)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                val filteredList = allCategories.filter {
                    it.category_name.contains(query, ignoreCase = true) || 
                    it.description.contains(query, ignoreCase = true)
                }
                adapter.updateList(filteredList)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // CORRECTED the entire function to use the right API call and response type
    private fun fetchCategories() {
        // Use the correct API function: getCategories()
        ApiClient.apiService.getCategories().enqueue(object : Callback<CategoryApiResponse> {
            override fun onResponse(
                call: Call<CategoryApiResponse>,
                response: Response<CategoryApiResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    // The data is now the correct type, no unsafe cast is needed
                    allCategories = response.body()?.data ?: emptyList()
                    adapter.updateList(allCategories)
                } else {
                    Toast.makeText(this@CategoriesActivity, "Failed to load categories", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CategoryApiResponse>, t: Throwable) {
                Toast.makeText(this@CategoriesActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
