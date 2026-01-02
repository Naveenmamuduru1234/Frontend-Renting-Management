package com.simats.equipmentrental

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CategoryAdapter(private var categoryList: List<CategoryData>) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    // Map icon names from backend to local drawable resources
    private val iconMap = mapOf(
        "ic_tractor" to R.drawable.ic_tractor,
        "ic_harvester" to R.drawable.ic_harvester,
        "ic_tiller" to R.drawable.ic_tiller,
        "ic_sprayer" to R.drawable.ic_sprayer,
        "ic_seeder" to R.drawable.ic_seeders,
        "ic_plough" to R.drawable.ic_ploughs,
        "ic_pump" to R.drawable.ic_pumps,
        "ic_thresher" to R.drawable.ic_threshers,
        "ic_settings" to R.drawable.ic_settings
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category_details, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = categoryList[position]
        holder.bind(category)
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, AllEquipmentActivity::class.java).apply {
                putExtra("category_name", category.category_name)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = categoryList.size

    fun updateList(newList: List<CategoryData>) {
        categoryList = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tvCategoryName)
        private val description: TextView = itemView.findViewById(R.id.tvCategoryDescription)
        private val count: TextView = itemView.findViewById(R.id.tvAvailableCount)
        private val icon: ImageView = itemView.findViewById(R.id.ivCategoryIcon)

        fun bind(item: CategoryData) {
            name.text = item.category_name
            description.text = item.description
            count.text = "${item.available_count}\navailable"

            // Use local drawable based on icon name from backend
            val iconRes = iconMap[item.icon] ?: R.drawable.ic_settings
            icon.setImageResource(iconRes)
        }
    }
}

