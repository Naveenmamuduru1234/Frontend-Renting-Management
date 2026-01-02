package com.simats.equipmentrental

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EquipmentListAdapter(private var equipmentList: List<EquipmentListItem>) : RecyclerView.Adapter<EquipmentListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_equipment_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(equipmentList[position])
    }

    override fun getItemCount(): Int = equipmentList.size

    fun filterList(filteredList: List<EquipmentListItem>) {
        equipmentList = filteredList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tvEquipmentName)
        private val specs: TextView = itemView.findViewById(R.id.tvEquipmentSpecs)
        private val location: TextView = itemView.findViewById(R.id.tvEquipmentLocation)
        private val price: TextView = itemView.findViewById(R.id.tvPricePerHour)
        private val rating: TextView = itemView.findViewById(R.id.tvRating)
        private val availability: TextView = itemView.findViewById(R.id.tvAvailability)
        private val icon: ImageView = itemView.findViewById(R.id.ivEquipmentIcon)

        fun bind(item: EquipmentListItem) {
            name.text = item.name
            specs.text = "${item.hp} HP • ${item.fuelType}"
            location.text = "${item.distance} km away"
            price.text = "₹${item.price}/hour"
            rating.text = item.rating.toString()
            availability.text = item.availability

            if (item.availability.equals("Available", ignoreCase = true)) {
                availability.setBackgroundResource(R.drawable.bg_availability_available)
                availability.setTextColor(itemView.context.getColor(R.color.available_text_color))
            } else {
                availability.setBackgroundResource(R.drawable.bg_availability_booked)
                availability.setTextColor(itemView.context.getColor(R.color.booked_text_color))
            }

            // --- CORRECTED: Navigate to the correct details page ---
            itemView.setOnClickListener {
                val context = itemView.context
                val intent = Intent(context, EquipmentDetailActivity::class.java).apply {
                    putExtra("equipment_id", item.id)
                }
                context.startActivity(intent)
            }
        }
    }
}

// UPDATED: Added 'id' to the data class 
data class EquipmentListItem(val id: Int, val name: String, val hp: Int, val fuelType: String, val distance: Double, val price: Int, val rating: Double, val availability: String, val icon: Int)
