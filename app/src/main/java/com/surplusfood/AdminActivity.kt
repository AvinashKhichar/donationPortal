package com.surplusfood.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.surplusfood.DonationAdapter
import com.surplusfood.R
import com.surplusfood.RetrofitInstance
import com.surplusfood.SessionManager
import com.surplusfood.activity.DetailsActivity
import com.surplusfood.data.Donation
import com.surplusfood.data.MessageResponse
import com.surplusfood.data.ProductIdRequest
import com.surplusfood.databinding.AdminBinding // Use ViewBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminActivity : AppCompatActivity(), DonationAdapter.OnDonationClickListener {

    private lateinit var binding: AdminBinding
    private lateinit var pendingAdapter: DonationAdapter
    private lateinit var approvedAdapter: DonationAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        sessionManager.checkLogin() // Ensures user is logged in

        binding = AdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogout.setOnClickListener {
            sessionManager.logoutUser()
            finish() // Close this activity
        }

        setupRecyclerViews()
        setupToggleButtons()

        binding.btnPending.performClick()
    }

    private fun setupRecyclerViews() {
        pendingAdapter = DonationAdapter(DonationAdapter.UserType.ADMIN, this)
        binding.rvPending.apply {
            layoutManager = LinearLayoutManager(this@AdminActivity)
            adapter = pendingAdapter
        }

        approvedAdapter = DonationAdapter(DonationAdapter.UserType.ADMIN, this)
        binding.rvApproved.apply {
            layoutManager = LinearLayoutManager(this@AdminActivity)
            adapter = approvedAdapter
        }
    }

    private fun setupToggleButtons() {
        binding.btnPending.setOnClickListener {
            toggleView(isPendingVisible = true)
            fetchPendingDonations()
        }
        binding.btnApproved.setOnClickListener {
            toggleView(isPendingVisible = false)
            fetchApprovedDonations()
        }
    }

    private fun toggleView(isPendingVisible: Boolean) {
        if (isPendingVisible) {
            binding.rvPending.visibility = View.VISIBLE
            binding.rvApproved.visibility = View.GONE
            binding.btnPending.alpha = 1.0f
            binding.btnApproved.alpha = 0.5f
        } else {
            binding.rvPending.visibility = View.GONE
            binding.rvApproved.visibility = View.VISIBLE
            binding.btnPending.alpha = 0.5f
            binding.btnApproved.alpha = 1.0f
        }
    }

    private fun fetchPendingDonations() {
        RetrofitInstance.apiInterface.getPendingDonations().enqueue(object : Callback<List<Donation>> {
            override fun onResponse(call: Call<List<Donation>>, response: Response<List<Donation>>) {
                if (response.isSuccessful) {
                    pendingAdapter.submitList(response.body() ?: emptyList())
                } else {
                    showToast("Failed to load pending donations")
                }
            }
            override fun onFailure(call: Call<List<Donation>>, t: Throwable) {
                showToast("Error: ${t.message}")
            }
        })
    }

    private fun fetchApprovedDonations() {
        RetrofitInstance.apiInterface.getApprovedDonations().enqueue(object : Callback<List<Donation>> {
            override fun onResponse(call: Call<List<Donation>>, response: Response<List<Donation>>) {
                if (response.isSuccessful) {
                    approvedAdapter.submitList(response.body() ?: emptyList())
                } else {
                    showToast("Failed to load approved donations")
                }
            }
            override fun onFailure(call: Call<List<Donation>>, t: Throwable) {
                showToast("Error: ${t.message}")
            }
        })
    }

    override fun onItemClick(donation: Donation) {
        // Navigate to DetailsActivity
        val intent = Intent(this, DetailsActivity::class.java)
        intent.putExtra("DONATION_ID", donation.id)
        startActivity(intent)
    }

    // In file: com/surplusfood/activity/AdminActivity.kt

// ... imports and class definition ...

    override fun onApproveClick(donation: Donation) {
        val request = ProductIdRequest(productId = donation.id)
        RetrofitInstance.apiInterface.approveDonation(request).enqueue(object : Callback<MessageResponse> {
            override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                if (response.isSuccessful) {
                    showToast(response.body()?.message ?: "Donation approved")
                    fetchPendingDonations() // Refresh the list
                } else {
                    // IMPROVED LOGGING: Show the actual error code and message
                    val errorBody = response.errorBody()?.string()
                    Log.e("AdminActivity", "Approve failed with code ${response.code()}: $errorBody")
                    showToast("Approve failed: ${response.message()}")
                }
            }
            override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                // IMPROVED LOGGING: Show the failure reason
                Log.e("AdminActivity", "Approve network failure", t)
                showToast("Error: ${t.message}")
            }
        })
    }

    override fun onRejectClick(donation: Donation) {
        val request = ProductIdRequest(productId = donation.id)
        RetrofitInstance.apiInterface.deleteDonation(request).enqueue(object : Callback<MessageResponse> {
            override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                if (response.isSuccessful) {
                    showToast(response.body()?.message ?: "Donation rejected")
                    fetchPendingDonations() // Refresh the list
                } else {
                    // IMPROVED LOGGING: Show the actual error code and message
                    val errorBody = response.errorBody()?.string()
                    Log.e("AdminActivity", "Reject failed with code ${response.code()}: $errorBody")
                    showToast("Reject failed: ${response.message()}")
                }
            }
            override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                // IMPROVED LOGGING: Show the failure reason
                Log.e("AdminActivity", "Reject network failure", t)
                showToast("Error: ${t.message}")
            }
        })
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}