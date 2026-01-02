package com.simats.equipmentrental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class BookingRequestsActivity : AppCompatActivity() {

    private lateinit var adapter: BookingRequestAdapter
    private val requests = mutableListOf<BookingRequest>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_requests)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        setupRecyclerView()
        loadSampleData()
    }

    private fun setupRecyclerView() {
        adapter = BookingRequestAdapter(
            requests,
            onAccept = { request -> handleAccept(request) },
            onDecline = { request -> handleDecline(request) }
        )
        
        findViewById<RecyclerView>(R.id.rvBookingRequests).apply {
            layoutManager = LinearLayoutManager(this@BookingRequestsActivity)
            adapter = this@BookingRequestsActivity.adapter
        }
    }

    private fun loadSampleData() {
        requests.addAll(listOf(
            BookingRequest(
                id = 1,
                userName = "Rajesh Kumar",
                equipmentName = "John Deere 5310",
                dateTime = "Nov 29, 8:00 AM",
                duration = "4 hours",
                location = "Village Road, Sector 12",
                earnings = 3400.0,
                status = "Pending"
            ),
            BookingRequest(
                id = 2,
                userName = "Amit Singh",
                equipmentName = "Mahindra 575 DI",
                dateTime = "Nov 30, 6:00 AM",
                duration = "8 hours",
                location = "Farm Plot 45",
                earnings = 4800.0,
                status = "Pending"
            ),
            BookingRequest(
                id = 3,
                userName = "Suresh Patel",
                equipmentName = "John Deere 5310",
                dateTime = "Dec 01, 9:00 AM",
                duration = "6 hours",
                location = "Green Fields, Block C",
                earnings = 5100.0,
                status = "Pending"
            )
        ))
        adapter.notifyDataSetChanged()
        updatePendingCount()
    }

    private fun handleAccept(request: BookingRequest) {
        AlertDialog.Builder(this)
            .setTitle("Accept Booking")
            .setMessage("Accept booking request from ${request.userName}?")
            .setPositiveButton("Accept") { _, _ ->
                requests.remove(request)
                adapter.notifyDataSetChanged()
                updatePendingCount()
                Toast.makeText(this, "Booking accepted!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleDecline(request: BookingRequest) {
        AlertDialog.Builder(this)
            .setTitle("Decline Booking")
            .setMessage("Decline booking request from ${request.userName}?")
            .setPositiveButton("Decline") { _, _ ->
                requests.remove(request)
                adapter.notifyDataSetChanged()
                updatePendingCount()
                Toast.makeText(this, "Booking declined", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updatePendingCount() {
        findViewById<TextView>(R.id.tvPendingCount).text = "${requests.size} pending requests"
    }
}

data class BookingRequest(
    val id: Int,
    val userName: String,
    val equipmentName: String,
    val dateTime: String,
    val duration: String,
    val location: String,
    val earnings: Double,
    val status: String
)

class BookingRequestAdapter(
    private val requests: List<BookingRequest>,
    private val onAccept: (BookingRequest) -> Unit,
    private val onDecline: (BookingRequest) -> Unit
) : RecyclerView.Adapter<BookingRequestAdapter.ViewHolder>() {

    private val colors = listOf("#0891B2", "#16A34A", "#7C3AED", "#DC2626", "#EA580C")

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvInitials: TextView = view.findViewById(R.id.tvInitials)
        val viewAvatarBg: View = view.findViewById(R.id.viewAvatarBg)
        val tvUserName: TextView = view.findViewById(R.id.tvUserName)
        val tvEquipmentName: TextView = view.findViewById(R.id.tvEquipmentName)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvDateTime: TextView = view.findViewById(R.id.tvDateTime)
        val tvDuration: TextView = view.findViewById(R.id.tvDuration)
        val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        val tvEarnings: TextView = view.findViewById(R.id.tvEarnings)
        val btnAccept: MaterialButton = view.findViewById(R.id.btnAccept)
        val btnDecline: MaterialButton = view.findViewById(R.id.btnDecline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_request, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requests[position]

        // Set user initials
        val initials = request.userName.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        holder.tvInitials.text = initials

        // Set avatar background color
        val colorHex = colors[position % colors.size]
        holder.viewAvatarBg.background.setTint(android.graphics.Color.parseColor(colorHex))

        holder.tvUserName.text = request.userName
        holder.tvEquipmentName.text = request.equipmentName
        holder.tvStatus.text = request.status
        holder.tvDateTime.text = request.dateTime
        holder.tvDuration.text = "Duration: ${request.duration}"
        holder.tvLocation.text = request.location
        holder.tvEarnings.text = "₹${request.earnings.toInt()}"

        holder.btnAccept.setOnClickListener { onAccept(request) }
        holder.btnDecline.setOnClickListener { onDecline(request) }
    }

    override fun getItemCount() = requests.size
}
