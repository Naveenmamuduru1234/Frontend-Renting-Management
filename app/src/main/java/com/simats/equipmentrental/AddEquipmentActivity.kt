package com.simats.equipmentrental

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class AddEquipmentActivity : AppCompatActivity() {

    private lateinit var imgEquipment: ImageView
    private var selectedImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_equipment)

        imgEquipment = findViewById(R.id.imgEquipment)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        imgEquipment.setOnClickListener { pickImage() }
        btnSubmit.setOnClickListener { uploadEquipment() }
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null) {
            data.data?.let {
                selectedImageUri = it
                imgEquipment.setImageURI(selectedImageUri)
            }
        }
    }


    private fun uploadEquipment() {
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            return
        }

        val name = findViewById<EditText>(R.id.etName).text.toString()
        val specification = findViewById<EditText>(R.id.etSpecification).text.toString()
        val type = findViewById<EditText>(R.id.etType).text.toString()
        val price = findViewById<EditText>(R.id.etPrice).text.toString()
        val availability = findViewById<EditText>(R.id.etAvailability).text.toString()
        val year = findViewById<EditText>(R.id.etYear).text.toString()
        val model = findViewById<EditText>(R.id.etModel).text.toString()
        val fuel = findViewById<EditText>(R.id.etFuel).text.toString()
        val power = findViewById<EditText>(R.id.etPower).text.toString()
        val insurance = findViewById<EditText>(R.id.etInsurance).text.toString()
        val description = findViewById<EditText>(R.id.etDescription).text.toString()

        val imagePath = getRealPathFromUri(selectedImageUri!!)
        if (imagePath == null) {
            Toast.makeText(this, "Could not get image path from URI", Toast.LENGTH_SHORT).show()
            return
        }
        val imageFile = File(imagePath)

        val imagePart = MultipartBody.Part.createFormData(
            "image",
            imageFile.name,
            imageFile.asRequestBody("image/*".toMediaTypeOrNull())
        )

        ApiClient.apiService.addEquipment(
            name = name.toRequestBody("text/plain".toMediaTypeOrNull()),
            specification = specification.toRequestBody("text/plain".toMediaTypeOrNull()),
            type = type.toRequestBody("text/plain".toMediaTypeOrNull()),
            price_per_hour = price.toRequestBody("text/plain".toMediaTypeOrNull()),
            availability = availability.toRequestBody("text/plain".toMediaTypeOrNull()),
            year = year.toRequestBody("text/plain".toMediaTypeOrNull()),
            model = model.toRequestBody("text/plain".toMediaTypeOrNull()),
            fuel_type = fuel.toRequestBody("text/plain".toMediaTypeOrNull()),
            power = power.toRequestBody("text/plain".toMediaTypeOrNull()),
            insurance = insurance.toRequestBody("text/plain".toMediaTypeOrNull()),
            description = description.toRequestBody("text/plain".toMediaTypeOrNull()),
            image = imagePart
        ).enqueue(object : Callback<GenericResponse> { // CORRECTED: Changed to GenericResponse

            override fun onResponse(
                call: Call<GenericResponse>,
                response: Response<GenericResponse>
            ) {
                if (response.isSuccessful) {
                    val message = response.body()?.message ?: "Equipment added successfully"
                    Toast.makeText(this@AddEquipmentActivity, message, Toast.LENGTH_LONG).show()

                    val intent = Intent(this@AddEquipmentActivity, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = "Error: ${response.code()} - ${response.message()}"
                    val fullErrorMessage = if (!errorBody.isNullOrEmpty()) {
                        "$errorMessage\n$errorBody"
                    } else {
                        errorMessage
                    }
                    Toast.makeText(this@AddEquipmentActivity, fullErrorMessage, Toast.LENGTH_LONG).show()
                    Log.e("AddEquipmentActivity", "Upload failed: $fullErrorMessage")
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(
                    this@AddEquipmentActivity,
                    "Upload failed: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
                Log.e("AddEquipmentActivity", "Upload failed", t)
            }
        })
    }

    private fun getRealPathFromUri(uri: Uri): String? {
        var path: String? = null
        val projection = arrayOf("_data")
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val columnIndex = cursor.getColumnIndex("_data")
                if (columnIndex != -1) {
                    path = cursor.getString(columnIndex)
                }
            }
        }
        return path
    }
}
