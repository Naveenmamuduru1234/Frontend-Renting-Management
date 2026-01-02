package com.simats.equipmentrental

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Locale

class BookingHistoryAdapter(
    private val bookings: List<BookingHistoryItem>
) : RecyclerView.Adapter<BookingHistoryAdapter.BookingViewHolder>() {

    class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivEquipmentImage: ImageView = view.findViewById(R.id.ivEquipmentImage)
        val tvEquipmentName: TextView = view.findViewById(R.id.tvEquipmentName)
        val tvEquipmentType: TextView = view.findViewById(R.id.tvEquipmentType)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvDates: TextView = view.findViewById(R.id.tvDates)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_history, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        
        holder.tvEquipmentName.text = booking.equipment_name ?: "Equipment"
        holder.tvEquipmentType.text = booking.type ?: "Unknown Type"
        
        // Format dates
        val dateText = formatDateRange(booking.start_date, booking.end_date)
        holder.tvDates.text = dateText
        
        // Format price
        holder.tvPrice.text = "₹${booking.total_price ?: "0"}"
        
        // Set status with appropriate background
        val status = booking.booking_status ?: "Pending"
        holder.tvStatus.text = status
        
        when (status.lowercase()) {
            "accepted", "confirmed" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_accepted)
            }
            "rejected", "cancelled" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected)
            }
            else -> {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
        }
        
        // Load equipment image
        Glide.with(holder.itemView.context)
            .load(booking.image)
            .placeholder(R.drawable.bg_gradient)
            .error(R.drawable.ic_image_error)
            .centerCrop()
            .into(holder.ivEquipmentImage)
    }

    override fun getItemCount(): Int = bookings.size

    private fun formatDateRange(startDate: String?, endDate: String?): String {
        if (startDate == null || endDate == null) return "Date not available"
        
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat("MMM dd", Locale.US)
            val yearFormat = SimpleDateFormat("yyyy", Locale.US)
            
            val start = inputFormat.parse(startDate)
            val end = inputFormat.parse(endDate)
            
            if (start != null && end != null) {
                "${outputFormat.format(start)} - ${outputFormat.format(end)}, ${yearFormat.format(end)}"
            } else {
                "$startDate - $endDate"
            }
        } catch (e: Exception) {
            "$startDate - $endDate"
        }
    }
}
