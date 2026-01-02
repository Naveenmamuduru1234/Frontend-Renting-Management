package com.simats.equipmentrental

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup

class EquipmentListActivity : AppCompatActivity() {

    private lateinit var adapter: EquipmentListAdapter
    private val allEquipment = mutableListOf<EquipmentListItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_equipment_list)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        populateEquipment()
        setupFilterChips()
    }

    private fun setupRecyclerView() {
        val rvEquipment = findViewById<RecyclerView>(R.id.rvEquipmentList)
        adapter = EquipmentListAdapter(allEquipment)
        rvEquipment.adapter = adapter
    }

    private fun populateEquipment() {
        allEquipment.addAll(listOf(
            EquipmentListItem(1, "John Deere 5310", 60, "Diesel", 2.5, 850, 4.8, "Available", R.drawable.ic_tractor),
            EquipmentListItem(2, "Mahindra 575 DI", 47, "Diesel", 3.2, 600, 4.6, "Available", R.drawable.ic_tractor),
            EquipmentListItem(3, "Swaraj 855 FE", 55, "Diesel", 4.8, 700, 4.7, "Available", R.drawable.ic_tractor),
            EquipmentListItem(4, "New Holland 3630", 55, "Diesel", 5.1, 750, 4.9, "Booked", R.drawable.ic_tractor),
            EquipmentListItem(5, "Farmtrac 60", 60, "Diesel", 6.3, 900, 4.5, "Available", R.drawable.ic_tractor)
        ))
        adapter.filterList(allEquipment)
    }

    private fun setupFilterChips() {
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)
        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            val filteredList = when (checkedId) {
                R.id.chip4050 -> allEquipment.filter { it.hp in 40..50 }
                R.id.chip5060 -> allEquipment.filter { it.hp in 51..60 }
                else -> allEquipment // R.id.chipAll or no selection
            }
            adapter.filterList(filteredList)
        }
    }
}
