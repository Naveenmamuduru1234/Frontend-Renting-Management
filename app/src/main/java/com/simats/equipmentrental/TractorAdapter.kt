package com.simats.equipmentrental

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TractorAdapter(
    private var tractorList: List<Tractor>,
    private val onItemClick: (Tractor) -> Unit
) : RecyclerView.Adapter<TractorAdapter.ViewHolder>() {

    fun updateList(newList: List<Tractor>) {
        tractorList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tractor, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tractor = tractorList[position]
        holder.bind(tractor)

        holder.itemView.setOnClickListener {
            onItemClick(tractor)
        }
    }

    override fun getItemCount(): Int = tractorList.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val name: TextView = itemView.findViewById(R.id.tvTractorName)
        private val specs: TextView = itemView.findViewById(R.id.tvTractorSpecs)
        private val location: TextView = itemView.findViewById(R.id.tvTractorLocation)
        private val price: TextView = itemView.findViewById(R.id.tvPricePerHour)
        private val rating: TextView = itemView.findViewById(R.id.tvRating)
        private val availability: TextView = itemView.findViewById(R.id.tvAvailability)
        private val icon: ImageView = itemView.findViewById(R.id.ivTractorIcon)

        fun bind(tractor: Tractor) {
            name.text = tractor.name
            specs.text = "${tractor.hp} HP • ${tractor.fuelType}"
            location.text = "${tractor.distance} km away"
            price.text = "₹${tractor.price}/hour"
            rating.text = tractor.rating.toString()
            availability.text = tractor.availability

            // The icon is set from the data model in the TractorListActivity
            icon.setImageResource(tractor.icon) 
        }
    }
}
