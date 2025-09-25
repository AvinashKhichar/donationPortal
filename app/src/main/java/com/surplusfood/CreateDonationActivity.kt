package com.surplusfood.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.surplusfood.RetrofitInstance
import com.surplusfood.SessionManager
import com.surplusfood.data.CreateDonation
import com.surplusfood.data.MessageResponse
import com.surplusfood.databinding.CreateDonationBinding // Use ViewBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CreateDonationActivity : AppCompatActivity() {

    private lateinit var binding: CreateDonationBinding
    private lateinit var sessionManager: SessionManager
    private var donorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = CreateDonationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val userDetails = sessionManager.getUserDetails()
        donorId = userDetails[SessionManager.KEY_USER_ID]

        // Handle case where user ID might be null
        if (donorId == null) {
            Toast.makeText(this, "Authentication error. Please log in again.", Toast.LENGTH_LONG).show()
            sessionManager.logoutUser()
            finish()
            return
        }

        binding.btnSubmitDonation.setOnClickListener {
            submitDonation()
        }
    }

    private fun submitDonation() {
        val foodName = binding.etFoodName.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val quantity = binding.etQuantity.text.toString().trim()

        if (foodName.isEmpty() || description.isEmpty() || location.isEmpty() || quantity.isEmpty()) {
            showToast("All fields are required")
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSubmitDonation.isEnabled = false

        val donationRequest = CreateDonation(
            userId = donorId!!, // Safe to use !! because we check for null in onCreate
            name = foodName,
            description = description,
            location = location,
            quantity = quantity
        )

        RetrofitInstance.apiInterface.createDonation(donationRequest).enqueue(object: Callback<MessageResponse>{
            override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                binding.progressBar.visibility = View.GONE
                binding.btnSubmitDonation.isEnabled = true
                if (response.isSuccessful) {
                    showToast(response.body()?.message ?: "Donation created successfully!")
                    finish() // Close the activity and go back to the list
                } else {
                    showToast("Failed to create donation")
                }
            }
            override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                binding.btnSubmitDonation.isEnabled = true
                showToast("Error: ${t.message}")
            }
        })
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}