package com.simats.equipmentrental

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial

class MyEquipmentAdapter(
    private val list: MutableList<Equipment>,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<MyEquipmentAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_equipment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val name: TextView = view.findViewById(R.id.tvEquipmentName)
        private val type: TextView = view.findViewById(R.id.tvEquipmentType)
        private val price: TextView = view.findViewById(R.id.tvPricePerHour)
        private val bookings: TextView = view.findViewById(R.id.tvBookingCount)
        private val availabilitySwitch: SwitchMaterial = view.findViewById(R.id.switchAvailability)
        private val editButton: MaterialButton = view.findViewById(R.id.btnEdit)
        private val deleteButton: MaterialButton = view.findViewById(R.id.btnDelete)

        fun bind(item: Equipment) {
            name.text = item.name
            type.text = item.type
            price.text = "₹${item.price_per_hour}/hour"
            bookings.text = "${item.bookings} bookings"
            availabilitySwitch.isChecked = item.availability == "Available"

            editButton.setOnClickListener {
                val intent = Intent(itemView.context, AddEquipmentActivity::class.java)
                intent.putExtra("equipment_id", item.id) // Pass ID to edit
                itemView.context.startActivity(intent)
            }

            deleteButton.setOnClickListener {
                showDeleteConfirmation(itemView.context, item.id)
            }
        }

        private fun showDeleteConfirmation(context: Context, equipmentId: Int) {
            AlertDialog.Builder(context)
                .setTitle("Delete Equipment")
                .setMessage("Are you sure you want to delete this equipment?")
                .setPositiveButton("Delete") { _, _ ->
                    onDelete(equipmentId)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
