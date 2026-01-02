package com.simats.equipmentrental

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var searchEditText: EditText
    private lateinit var categoryGrid: GridLayout
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvLocation: TextView

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    // Icon mapping for categories
    private val categoryIconMap = mapOf(
        "Tractor" to R.drawable.ic_tractor_new,
        "Tractors" to R.drawable.ic_tractor_new,
        "tractor" to R.drawable.ic_tractor_new,
        "Harvester" to R.drawable.ic_harvester_new,
        "Harvesters" to R.drawable.ic_harvester_new,
        "Tiller" to R.drawable.ic_tiller_new,
        "Tillers" to R.drawable.ic_tiller_new,
        "Sprayer" to R.drawable.ic_sprayer_new,
        "Sprayers" to R.drawable.ic_sprayer_new,
        "Plough" to R.drawable.ic_plough,
        "Ploughs" to R.drawable.ic_plough,
        "Seeder" to R.drawable.ic_seeder,
        "Seeders" to R.drawable.ic_seeder,
        "Cultivator" to R.drawable.ic_tiller_new,
        "Cultivators" to R.drawable.ic_tiller_new,
        "Rotavator" to R.drawable.ic_tiller_new,
        "Rotavators" to R.drawable.ic_tiller_new
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        searchEditText = findViewById(R.id.etSearch)
        categoryGrid = findViewById(R.id.category_grid)
        tvLocation = findViewById(R.id.tvLocation)

        // Initialize location client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Notifications icon - connect to NotificationsActivity
        val notificationsIcon = findViewById<ImageView>(R.id.ivNotifications)
        notificationsIcon.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        // AI Chat card - connect to AISupportActivity
        val aiChatCard = findViewById<MaterialCardView>(R.id.cvAiChat)
        aiChatCard.setOnClickListener {
            startActivity(Intent(this, AISupportActivity::class.java))
        }

        val seeAllCategories = findViewById<TextView>(R.id.tvSeeAllCategories)
        seeAllCategories.setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }

        // Navigate to Booking History
        val viewAllBookings = findViewById<TextView>(R.id.tvViewAllBookings)
        viewAllBookings.setOnClickListener {
            startActivity(Intent(this, BookingHistoryActivity::class.java))
        }

        // Display logged-in user's name
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userName = sharedPref.getString("user_name", "Guest")
        findViewById<TextView>(R.id.tvUserName).text = userName

        // Location click - refresh location
        findViewById<android.widget.LinearLayout>(R.id.llLocation).setOnClickListener {
            getCurrentLocation()
        }

        // Check and request location permission
        checkLocationPermissionAndFetch()

        setupBottomNavigation()
        setupSearch()
        fetchCategoriesFromBackend()
        setupBookings()
    }

    private fun checkLocationPermissionAndFetch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        } else {
            // Request permission
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            tvLocation.text = "Location permission required"
            return
        }

        tvLocation.text = "Getting location..."

        val cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    getAddressFromLocation(location.latitude, location.longitude)
                } else {
                    // Try last known location
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLocation: Location? ->
                        if (lastLocation != null) {
                            getAddressFromLocation(lastLocation.latitude, lastLocation.longitude)
                        } else {
                            tvLocation.text = "Unable to get location"
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("HomeActivity", "Location fetch failed: ${e.message}")
                tvLocation.text = "Location unavailable"
            }
    }

    private fun getAddressFromLocation(latitude: Double, longitude: Double) {
        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val locality = address.locality ?: address.subAdminArea ?: ""
                val state = address.adminArea ?: ""
                val locationText = if (locality.isNotEmpty() && state.isNotEmpty()) {
                    "$locality, $state"
                } else if (state.isNotEmpty()) {
                    state
                } else {
                    "Lat: ${"%.2f".format(latitude)}, Lng: ${"%.2f".format(longitude)}"
                }
                tvLocation.text = locationText

                // Save location to preferences
                getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
                    .edit()
                    .putString("user_location", locationText)
                    .apply()
            } else {
                tvLocation.text = "Location found"
            }
        } catch (e: Exception) {
            Log.e("HomeActivity", "Geocoder error: ${e.message}")
            tvLocation.text = "Lat: ${"%.2f".format(latitude)}, Lng: ${"%.2f".format(longitude)}"
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                tvLocation.text = "Location permission denied"
                Toast.makeText(this, "Location permission is required to show nearby equipment", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home
                    true
                }
                R.id.nav_dashboard -> {
                    startActivity(Intent(this, OwnerHomeActivity::class.java))
                    true
                }
                R.id.nav_support -> {
                    startActivity(Intent(this, AISupportActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Reset bottom nav selection when returning
        findViewById<BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.nav_home
    }

    private fun setupSearch() {
        // Handle search when user presses enter/search on keyboard
        searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val query = searchEditText.text.toString().trim()
                if (query.isNotEmpty()) {
                    navigateToSearchResults(query)
                }
                true
            } else {
                false
            }
        }
    }

    private fun navigateToSearchResults(query: String) {
        val intent = Intent(this, AllEquipmentActivity::class.java)
        intent.putExtra("search_query", query)
        startActivity(intent)
    }

    private fun fetchCategoriesFromBackend() {
        ApiClient.apiService.getCategories().enqueue(object : Callback<CategoryApiResponse> {
            override fun onResponse(call: Call<CategoryApiResponse>, response: Response<CategoryApiResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    val categories = response.body()?.data ?: emptyList()
                    displayCategories(categories)
                } else {
                    // Fallback to default categories if API fails
                    displayDefaultCategories()
                }
            }

            override fun onFailure(call: Call<CategoryApiResponse>, t: Throwable) {
                Log.e("HomeActivity", "Failed to fetch categories", t)
                // Fallback to default categories
                displayDefaultCategories()
            }
        })
    }

    private fun displayCategories(categories: List<CategoryData>) {
        categoryGrid.removeAllViews()

        for (categoryData in categories) {
            val categoryView = layoutInflater.inflate(R.layout.item_category, categoryGrid, false)
            categoryView.findViewById<TextView>(R.id.tvCategoryName).text = categoryData.category_name
            categoryView.findViewById<TextView>(R.id.tvCategoryCount).text = "${categoryData.available_count} available"
            
            // Get icon from map or use default
            val iconRes = categoryIconMap[categoryData.category_name] ?: R.drawable.ic_settings
            categoryView.findViewById<ImageView>(R.id.ivCategoryIcon).setImageResource(iconRes)

            categoryView.setOnClickListener {
                val intent = Intent(this, AllEquipmentActivity::class.java)
                intent.putExtra("category_name", categoryData.category_name)
                startActivity(intent)
            }

            categoryGrid.addView(categoryView)
        }
    }

    private fun displayDefaultCategories() {
        val defaultCategories = listOf(
            Category("Tractors", "45 available", R.drawable.ic_tractor_new),
            Category("Harvesters", "28 available", R.drawable.ic_harvester_new),
            Category("Tillers", "32 available", R.drawable.ic_tiller_new),
            Category("Sprayers", "19 available", R.drawable.ic_sprayer_new),
            Category("Ploughs", "24 available", R.drawable.ic_plough),
            Category("Seeders", "15 available", R.drawable.ic_seeder),
            Category("Cultivators", "21 available", R.drawable.ic_tiller_new),
            Category("Rotavators", "18 available", R.drawable.ic_tiller_new)
        )

        categoryGrid.removeAllViews()

        for (category in defaultCategories) {
            val categoryView = layoutInflater.inflate(R.layout.item_category, categoryGrid, false)
            categoryView.findViewById<TextView>(R.id.tvCategoryName).text = category.name
            categoryView.findViewById<TextView>(R.id.tvCategoryCount).text = category.count
            categoryView.findViewById<ImageView>(R.id.ivCategoryIcon).setImageResource(category.icon)

            categoryView.setOnClickListener {
                val intent = Intent(this, AllEquipmentActivity::class.java)
                intent.putExtra("category_name", category.name)
                startActivity(intent)
            }

            categoryGrid.addView(categoryView)
        }
    }

    private fun setupBookings() {
        val rvBookings = findViewById<RecyclerView>(R.id.rvBookings)
        rvBookings.layoutManager = LinearLayoutManager(this)

        val bookings = listOf(
            Booking("55 HP Tractor", "Tomorrow, 8:00 AM", "Village Road, Sector 12", "Confirmed", "₹1,000", R.drawable.ic_calendar)
        )

        rvBookings.adapter = BookingAdapter(bookings)
    }
}

// Data classes for the adapters
data class Category(val name: String, val count: String, val icon: Int)
data class Booking(val name: String, val dateTime: String, val location: String, val status: String, val price: String, val icon: Int)

