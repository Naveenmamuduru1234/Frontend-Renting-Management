package com.simats.equipmentrental

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class EquipmentAdapter(
    private val list: List<Equipment>
) : RecyclerView.Adapter<EquipmentAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgEquipment)
        val name: TextView = view.findViewById(R.id.tvName)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val availability: TextView = view.findViewById(R.id.tvAvailability)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_equipment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.name.text = item.name ?: "No Name"
        holder.price.text = "₹${item.price_per_hour ?: "0"} / hour"
        holder.availability.text = item.availability ?: "Unknown"

        Glide.with(holder.itemView.context)
            .load(item.image_url)
            //.placeholder(R.drawable.ic_placeholder)
            //.error(R.drawable.ic_placeholder)
            .into(holder.img)

        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, EquipmentDetailActivity::class.java)
            intent.putExtra("equipment_id", item.id)
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = list.size
}
