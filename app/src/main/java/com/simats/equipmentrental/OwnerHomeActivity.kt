package com.simats.equipmentrental

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

class OwnerHomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_home)

        setupBottomNavigation()
        setupDashboard()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_dashboard

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    // Already on dashboard
                    true
                }
                R.id.nav_notifications -> {
                    startActivity(Intent(this, NotificationsActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupDashboard() {
        val myEquipmentCard = findViewById<MaterialCardView>(R.id.llMyEquipment)
        val bookingRequestsCard = findViewById<MaterialCardView>(R.id.llBookingRequests)
        val analyticsCard = findViewById<MaterialCardView>(R.id.llAnalytics)
        val insuranceCard = findViewById<MaterialCardView>(R.id.llInsurance)
        val backButton = findViewById<ImageView>(R.id.ivBack)

        myEquipmentCard.setOnClickListener {
            startActivity(Intent(this, MyEquipmentActivity::class.java))
        }

        bookingRequestsCard.setOnClickListener {
            startActivity(Intent(this, BookingRequestsActivity::class.java))
        }

        analyticsCard.setOnClickListener {
            startActivity(Intent(this, AnalyticsActivity::class.java))
        }

        insuranceCard.setOnClickListener {
            startActivity(Intent(this, InsuranceActivity::class.java))
        }

        backButton.setOnClickListener {
            finish()
        }

        setupStatsCards()
    }

    private fun setupStatsCards() {
        val grid = findViewById<GridLayout>(R.id.stats_grid)

        // Card 1: This Month
        val card1 = grid.getChildAt(0)
        updateStatCard(card1, R.drawable.ic_chart, "This Month", "₹45,600")

        // Card 2: Bookings
        val card2 = grid.getChildAt(1)
        updateStatCard(card2, R.drawable.ic_bookings, "Bookings", "24")

        // Card 3: Equipment
        val card3 = grid.getChildAt(2)
        updateStatCard(card3, R.drawable.ic_equipment, "Equipment", "3")

        // Card 4: Rating
        val card4 = grid.getChildAt(3)
        updateStatCard(card4, R.drawable.ic_rating, "Rating", "4.8")
    }

    private fun updateStatCard(card: View, iconRes: Int, label: String, value: String) {
        card.findViewById<ImageView>(R.id.ivStatIcon).setImageResource(iconRes)
        card.findViewById<TextView>(R.id.tvStatLabel).text = label
        card.findViewById<TextView>(R.id.tvStatValue).text = value
    }

    override fun onResume() {
        super.onResume()
        // Reset bottom nav selection when returning
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_dashboard
    }
}
