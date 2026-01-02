package com.simats.equipmentrental

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OperatorAdapter(
    private var operators: List<OperatorData>,
    private val onOperatorClick: (OperatorData) -> Unit
) : RecyclerView.Adapter<OperatorAdapter.OperatorViewHolder>() {

    private val colors = listOf("#0891B2", "#16A34A", "#7C3AED", "#DC2626", "#EA580C")

    inner class OperatorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInitials: TextView = itemView.findViewById(R.id.tvInitials)
        val tvOperatorName: TextView = itemView.findViewById(R.id.tvOperatorName)
        val tvVerified: TextView = itemView.findViewById(R.id.tvVerified)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvExperience: TextView = itemView.findViewById(R.id.tvExperience)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
        val tvJobsCompleted: TextView = itemView.findViewById(R.id.tvJobsCompleted)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OperatorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_operator, parent, false)
        return OperatorViewHolder(view)
    }

    override fun onBindViewHolder(holder: OperatorViewHolder, position: Int) {
        val operator = operators[position]

        // Set initials
        val name = operator.operatorName ?: "Op"
        val initials = name.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        holder.tvInitials.text = initials

        // Set background color based on position
        val colorHex = colors[position % colors.size]
        val drawable = holder.tvInitials.background.mutate()
        drawable.setTint(android.graphics.Color.parseColor(colorHex))
        holder.tvInitials.background = drawable

        holder.tvOperatorName.text = operator.operatorName ?: "Unknown"
        holder.tvVerified.visibility = if (operator.isVerified == true) View.VISIBLE else View.GONE
        holder.tvRating.text = String.format("%.1f", operator.avgRating ?: 4.5f)
        holder.tvExperience.text = operator.experience ?: "N/A"
        holder.tvDistance.text = "${operator.distanceKm ?: 0.0} km away"
        holder.tvJobsCompleted.text = "${operator.jobsCompleted ?: 0} jobs completed"
        holder.tvPrice.text = "₹${operator.pricePerHour ?: 300}"

        holder.itemView.setOnClickListener {
            onOperatorClick(operator)
        }
    }

    override fun getItemCount(): Int = operators.size

    fun updateList(newOperators: List<OperatorData>) {
        operators = newOperators
        notifyDataSetChanged()
    }

    fun sortByRating() {
        operators = operators.sortedByDescending { it.avgRating }
        notifyDataSetChanged()
    }

    fun sortByDistance() {
        operators = operators.sortedBy { it.distanceKm }
        notifyDataSetChanged()
    }

    fun sortByRecommended() {
        // Sort by a combination of rating and jobs completed
        operators = operators.sortedByDescending { 
            (it.avgRating ?: 0f) * 0.6f + (it.jobsCompleted ?: 0).toFloat() * 0.01f 
        }
        notifyDataSetChanged()
    }
}
