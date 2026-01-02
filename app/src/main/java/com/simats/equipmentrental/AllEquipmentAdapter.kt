package com.simats.equipmentrental

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class AllEquipmentAdapter(private var equipmentList: List<EquipmentData>) : RecyclerView.Adapter<AllEquipmentAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_equipment_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val equipment = equipmentList[position]
        holder.bind(equipment)
        
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EquipmentDetailActivity::class.java).apply {
                putExtra("equipment_id", equipment.id.toIntOrNull() ?: -1)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = equipmentList.size

    fun updateList(newList: List<EquipmentData>) {
        equipmentList = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tvEquipmentName)
        private val price: TextView = itemView.findViewById(R.id.tvPrice)
        private val availability: TextView = itemView.findViewById(R.id.tvAvailability)
        private val image: ImageView = itemView.findViewById(R.id.ivEquipmentImage)
        private val specification: TextView = itemView.findViewById(R.id.tvSpecification)
        private val power: TextView = itemView.findViewById(R.id.tvPower)
        private val fuelType: TextView = itemView.findViewById(R.id.tvFuelType)
        private val year: TextView = itemView.findViewById(R.id.tvYear)
        private val model: TextView = itemView.findViewById(R.id.tvModel)

        fun bind(item: EquipmentData) {
            val context = itemView.context
            
            // Basic info
            name.text = item.equipment_name
            price.text = "₹${item.price_per_hour}/hr"
            
            // Specification
            specification.text = item.specification ?: "No specification"
            
            // Power
            power.text = item.power ?: "N/A"
            
            // Fuel Type
            fuelType.text = item.fuel_type ?: "N/A"
            
            // Year
            year.text = item.year ?: "N/A"
            
            // Model
            model.text = "Model: ${item.model ?: "N/A"}"
            
            // Availability with color styling
            availability.text = item.availability
            if (item.availability.equals("Available", ignoreCase = true)) {
                availability.setTextColor(ContextCompat.getColor(context, R.color.available_text_color))
                availability.setBackgroundResource(R.drawable.bg_available_chip)
            } else {
                availability.setTextColor(ContextCompat.getColor(context, R.color.booked_text_color))
                availability.setBackgroundResource(R.drawable.bg_availability_booked)
            }

            // Load image with Glide - check both image_url and image fields
            val imageUrl = item.image_url.ifEmpty { item.image ?: "" }
            Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_tractor)
                .error(R.drawable.ic_tractor)
                .into(image)
        }
    }
}
