package com.simats.equipmentrental

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etLocation: EditText
    private lateinit var etFarmSize: EditText
    private lateinit var etCrops: EditText
    private lateinit var tvInitials: TextView
    private lateinit var ivProfileImage: ImageView
    private lateinit var btnSaveChanges: MaterialButton

    private var selectedImageUri: Uri? = null
    private var selectedImageFile: File? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                displaySelectedImage(uri)
                copyImageToCache(uri)
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, "Permission needed to select image", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        initViews()
        loadUserData()
        setupClickListeners()
    }

    private fun initViews() {
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etLocation = findViewById(R.id.etLocation)
        etFarmSize = findViewById(R.id.etFarmSize)
        etCrops = findViewById(R.id.etCrops)
        tvInitials = findViewById(R.id.tvInitials)
        btnSaveChanges = findViewById(R.id.btnSaveChanges)
        
        // Try to find profile image view if it exists in layout
        ivProfileImage = findViewById(R.id.ivProfileImage) ?: ImageView(this)
    }

    private fun loadUserData() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        
        val userName = sharedPref.getString("user_name", "") ?: ""
        val userEmail = sharedPref.getString("user_email", "") ?: ""
        val userPhone = sharedPref.getString("user_mobile", "") ?: ""
        val userLocation = sharedPref.getString("user_location", "") ?: ""
        val farmSize = sharedPref.getString("user_farm_size", "") ?: ""
        val crops = sharedPref.getString("user_crops", "") ?: ""
        val profileImage = sharedPref.getString("user_profile_image", "") ?: ""

        etFullName.setText(userName)
        etEmail.setText(userEmail)
        etPhone.setText(userPhone)
        etLocation.setText(userLocation)
        etFarmSize.setText(farmSize)
        etCrops.setText(crops)

        // Set initials
        updateInitials(userName)

        // Load profile image if exists
        if (profileImage.isNotEmpty()) {
            loadProfileImage(profileImage)
        }
    }

    private fun loadProfileImage(imageUrl: String) {
        try {
            val fullUrl = if (imageUrl.startsWith("http")) {
                imageUrl
            } else {
                ApiClient.BASE_URL + imageUrl
            }
            Glide.with(this)
                .load(fullUrl)
                .placeholder(R.drawable.bg_owner_initials)
                .error(R.drawable.bg_owner_initials)
                .circleCrop()
                .into(ivProfileImage)
            
            // Hide initials when image is loaded
            tvInitials.alpha = 0f
        } catch (e: Exception) {
            // Ignore, show initials instead
        }
    }

    private fun updateInitials(name: String) {
        val initials = name.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        tvInitials.text = initials.ifEmpty { "U" }
    }

    private fun setupClickListeners() {
        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        findViewById<ImageView>(R.id.ivCamera).setOnClickListener {
            showImagePickerDialog()
        }

        btnSaveChanges.setOnClickListener {
            saveChanges()
        }

        // Update initials when name changes
        etFullName.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                updateInitials(etFullName.text.toString())
            }
        }
    }

    private fun showImagePickerDialog() {
        AlertDialog.Builder(this)
            .setTitle("Select Image")
            .setItems(arrayOf("Gallery", "Camera", "Remove Photo")) { _, which ->
                when (which) {
                    0 -> checkPermissionAndOpenPicker()
                    1 -> Toast.makeText(this, "Camera feature coming soon", Toast.LENGTH_SHORT).show()
                    2 -> removeProfilePhoto()
                }
            }
            .show()
    }

    private fun checkPermissionAndOpenPicker() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU -> {
                openImagePicker() // No permission needed for photo picker on Android 13+
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }

    private fun displaySelectedImage(uri: Uri) {
        Glide.with(this)
            .load(uri)
            .circleCrop()
            .into(ivProfileImage)
        tvInitials.alpha = 0f
    }

    private fun copyImageToCache(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(cacheDir, "profile_temp_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            selectedImageFile = file
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to process image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun removeProfilePhoto() {
        selectedImageUri = null
        selectedImageFile = null
        tvInitials.alpha = 1f
        ivProfileImage.setImageDrawable(null)
        Toast.makeText(this, "Profile photo removed", Toast.LENGTH_SHORT).show()
    }

    private fun saveChanges() {
        val name = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val farmSize = etFarmSize.text.toString().trim()
        val crops = etCrops.text.toString().trim()

        // Basic validation
        if (name.isEmpty()) {
            etFullName.error = "Name is required"
            return
        }
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            return
        }

        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            // Fallback to local save only
            saveLocally(name, email, phone, location, farmSize, crops)
            return
        }

        btnSaveChanges.isEnabled = false
        btnSaveChanges.text = "Saving..."

        // Prepare multipart request
        val userIdBody = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val nameBody = name.toRequestBody("text/plain".toMediaTypeOrNull())
        val emailBody = email.toRequestBody("text/plain".toMediaTypeOrNull())
        val mobileBody = phone.toRequestBody("text/plain".toMediaTypeOrNull())
        val locationBody = location.toRequestBody("text/plain".toMediaTypeOrNull())

        val imagePart: MultipartBody.Part? = selectedImageFile?.let { file ->
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("image", file.name, requestFile)
        }

        ApiClient.apiService.updateProfile(
            userId = userIdBody,
            name = nameBody,
            email = emailBody,
            mobile = mobileBody,
            location = locationBody,
            image = imagePart
        ).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                btnSaveChanges.isEnabled = true
                btnSaveChanges.text = "Save Changes"

                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    saveLocally(name, email, phone, location, farmSize, crops)
                    Toast.makeText(
                        this@EditProfileActivity,
                        "Profile updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    // Still save locally
                    saveLocally(name, email, phone, location, farmSize, crops)
                    Toast.makeText(
                        this@EditProfileActivity,
                        "Saved locally. Server sync pending.",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                btnSaveChanges.isEnabled = true
                btnSaveChanges.text = "Save Changes"
                
                // Still save locally
                saveLocally(name, email, phone, location, farmSize, crops)
                Toast.makeText(
                    this@EditProfileActivity,
                    "Saved locally. Server sync pending.",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        })
    }

    private fun saveLocally(name: String, email: String, phone: String, 
                           location: String, farmSize: String, crops: String) {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        sharedPref.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_mobile", phone)
            putString("user_location", location)
            putString("user_farm_size", farmSize)
            putString("user_crops", crops)
            apply()
        }
    }
}
