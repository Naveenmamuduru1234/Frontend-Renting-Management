package com.simats.equipmentrental

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class BookingAdapter(private val bookings: List<Booking>) : RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(bookings[position])
    }

    override fun getItemCount(): Int = bookings.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tvEquipmentName)
        private val date: TextView = itemView.findViewById(R.id.tvBookingDate)
        private val location: TextView = itemView.findViewById(R.id.tvBookingLocation)
        private val status: TextView = itemView.findViewById(R.id.tvBookingStatus)
        private val price: TextView = itemView.findViewById(R.id.tvBookingPrice)
        private val icon: ImageView = itemView.findViewById(R.id.ivBookingIcon)

        fun bind(booking: Booking) {
            name.text = booking.name
            date.text = booking.dateTime
            location.text = booking.location
            status.text = booking.status
            price.text = booking.price
            icon.setImageResource(booking.icon)
        }
    }
}
