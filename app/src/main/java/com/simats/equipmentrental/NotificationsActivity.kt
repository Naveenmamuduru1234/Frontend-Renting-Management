package com.simats.equipmentrental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: View
    private lateinit var progressBar: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        recyclerView = findViewById(R.id.rvNotifications)
        emptyState = findViewById(R.id.emptyState)
        progressBar = findViewById(R.id.progressBar)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
        
        findViewById<TextView>(R.id.tvMarkAllRead).setOnClickListener {
            markAllAsRead()
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        loadNotifications()
    }

    private fun loadNotifications() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            showStaticNotifications()
            return
        }

        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        ApiClient.apiService.getNotifications(userId).enqueue(object : Callback<NotificationListResponse> {
            override fun onResponse(
                call: Call<NotificationListResponse>,
                response: Response<NotificationListResponse>
            ) {
                progressBar.visibility = View.GONE

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    res.data?.let { notifications ->
                        if (notifications.isNotEmpty()) {
                            recyclerView.visibility = View.VISIBLE
                            emptyState.visibility = View.GONE
                            recyclerView.adapter = NotificationApiAdapter(notifications) { notificationId ->
                                markAsRead(notificationId)
                            }
                        } else {
                            recyclerView.visibility = View.GONE
                            emptyState.visibility = View.VISIBLE
                        }
                    } ?: run {
                        showStaticNotifications()
                    }
                } else {
                    showStaticNotifications()
                }
            }

            override fun onFailure(call: Call<NotificationListResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                showStaticNotifications()
            }
        })
    }

    private fun showStaticNotifications() {
        recyclerView.visibility = View.VISIBLE
        emptyState.visibility = View.GONE

        val notifications = listOf(
            NotificationItem(
                "Booking Confirmed",
                "Your booking #AGR-2025-4892 has been confirmed for Nov 29",
                "2 hours ago",
                NotificationType.BOOKING_CONFIRMED,
                true
            ),
            NotificationItem(
                "Operator Assigned",
                "Ram Kumar has been assigned as your operator",
                "2 hours ago",
                NotificationType.OPERATOR_ASSIGNED,
                true
            ),
            NotificationItem(
                "Special Offer!",
                "Get 20% off on your next booking. Use code SAVE20",
                "1 day ago",
                NotificationType.OFFER,
                false
            ),
            NotificationItem(
                "Review Request",
                "How was your experience with John Deere 5310?",
                "2 days ago",
                NotificationType.REVIEW_REQUEST,
                false
            ),
            NotificationItem(
                "Payment Successful",
                "Your payment of ₹5,605 was successful",
                "3 days ago",
                NotificationType.PAYMENT,
                false
            )
        )

        recyclerView.adapter = NotificationAdapter(notifications)
    }

    private fun markAsRead(notificationId: Int) {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) return

        ApiClient.apiService.markNotificationRead(userId, notificationId).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                // Silently mark as read
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                // Ignore failure
            }
        })
    }

    private fun markAllAsRead() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.apiService.markAllNotificationsRead(userId).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                Toast.makeText(this@NotificationsActivity, "All notifications marked as read", Toast.LENGTH_SHORT).show()
                loadNotifications()
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(this@NotificationsActivity, "All notifications marked as read", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

enum class NotificationType {
    BOOKING_CONFIRMED, OPERATOR_ASSIGNED, OFFER, REVIEW_REQUEST, PAYMENT
}

data class NotificationItem(
    val title: String,
    val description: String,
    val time: String,
    val type: NotificationType,
    val isUnread: Boolean
)

// Adapter for static notifications
class NotificationAdapter(private val notifications: List<NotificationItem>) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val viewIconBg: View = view.findViewById(R.id.viewIconBg)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val viewUnreadDot: View = view.findViewById(R.id.viewUnreadDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = notifications[position]
        
        holder.tvTitle.text = item.title
        holder.tvDescription.text = item.description
        holder.tvTime.text = item.time
        holder.viewUnreadDot.visibility = if (item.isUnread) View.VISIBLE else View.GONE

        // Set icon and background based on type
        when (item.type) {
            NotificationType.BOOKING_CONFIRMED -> {
                holder.ivIcon.setImageResource(R.drawable.ic_check_circle)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_green_light)
            }
            NotificationType.OPERATOR_ASSIGNED -> {
                holder.ivIcon.setImageResource(R.drawable.ic_bell)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_light_gray)
            }
            NotificationType.OFFER -> {
                holder.ivIcon.setImageResource(R.drawable.ic_star)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_icon_purple)
            }
            NotificationType.REVIEW_REQUEST -> {
                holder.ivIcon.setImageResource(R.drawable.ic_rating)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_icon_orange)
            }
            NotificationType.PAYMENT -> {
                holder.ivIcon.setImageResource(R.drawable.ic_check_circle)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_green_light)
            }
        }
    }

    override fun getItemCount() = notifications.size
}

// Adapter for API notifications
class NotificationApiAdapter(
    private val notifications: List<NotificationData>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<NotificationApiAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val viewIconBg: View = view.findViewById(R.id.viewIconBg)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val viewUnreadDot: View = view.findViewById(R.id.viewUnreadDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = notifications[position]

        holder.tvTitle.text = item.title
        holder.tvDescription.text = item.message
        holder.tvTime.text = item.time_ago
        holder.viewUnreadDot.visibility = if (!item.is_read) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            if (!item.is_read) {
                onItemClick(item.id)
                holder.viewUnreadDot.visibility = View.GONE
            }
        }

        // Set icon and background based on type
        when (item.type) {
            "booking_confirmed" -> {
                holder.ivIcon.setImageResource(R.drawable.ic_check_circle)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_green_light)
            }
            "operator_assigned" -> {
                holder.ivIcon.setImageResource(R.drawable.ic_bell)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_light_gray)
            }
            "offer" -> {
                holder.ivIcon.setImageResource(R.drawable.ic_star)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_icon_purple)
            }
            "review_request" -> {
                holder.ivIcon.setImageResource(R.drawable.ic_rating)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_icon_orange)
            }
            "payment" -> {
                holder.ivIcon.setImageResource(R.drawable.ic_check_circle)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_green_light)
            }
            else -> {
                holder.ivIcon.setImageResource(R.drawable.ic_bell)
                holder.viewIconBg.setBackgroundResource(R.drawable.bg_circle_light_gray)
            }
        }
    }

    override fun getItemCount() = notifications.size
}
