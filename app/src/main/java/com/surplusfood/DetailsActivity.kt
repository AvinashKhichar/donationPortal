// In file: com/surplusfood/activity/DetailsActivity.kt

package com.surplusfood.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.surplusfood.RetrofitInstance
import com.surplusfood.data.Donation
import com.surplusfood.data.UserIdRequest
import com.surplusfood.databinding.DetailsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: DetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.Arrow.setOnClickListener {
            finish() // Go back to the previous screen
        }

        val donationId = intent.getStringExtra("DONATION_ID")
        if (donationId == null) {
            showToast("Error: Donation ID not found")
            finish()
            return
        }

        fetchDonationDetails(donationId)
    }

    private fun fetchDonationDetails(id: String) {
        val request = UserIdRequest(id = id)
        RetrofitInstance.apiInterface.getDonationByProductId(request).enqueue(object: Callback<Donation> {
            override fun onResponse(call: Call<Donation>, response: Response<Donation>) {
                if (response.isSuccessful && response.body() != null) {
                    populateUI(response.body()!!)
                } else {
                    showToast("Failed to load details")
                }
            }
            override fun onFailure(call: Call<Donation>, t: Throwable) {
                showToast("Error: ${t.message}")
            }
        })
    }

    private fun populateUI(donation: Donation) {
        binding.naam.text = donation.name
        binding.desc.text = donation.description
        binding.location.text = "Location: ${donation.location}"
        binding.availableQuantity.text = "Quantity: ${donation.quantity}"
        // You can add more fields here if needed
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}