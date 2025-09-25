// In file: com/surplusfood/activity/DonorActivity.kt

package com.surplusfood.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.surplusfood.DonationAdapter
import com.surplusfood.RetrofitInstance
import com.surplusfood.SessionManager
import com.surplusfood.data.Donation
import com.surplusfood.data.UserIdRequest
import com.surplusfood.databinding.DonorBinding // Use ViewBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DonorActivity : AppCompatActivity(), DonationAdapter.OnDonationClickListener {

    private lateinit var binding: DonorBinding
    private lateinit var pendingAdapter: DonationAdapter
    private lateinit var approvedAdapter: DonationAdapter
    private lateinit var sessionManager: SessionManager
    private var donorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DonorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        sessionManager.checkLogin()

        val userDetails = sessionManager.getUserDetails()
        donorId = userDetails[SessionManager.KEY_USER_ID]

        binding.btnLogout.setOnClickListener {
            sessionManager.logoutUser()
            finish() // Close this activity
        }

        setupRecyclerViews()
        setupToggleButtons()

        binding.btnCreate.setOnClickListener {
            startActivity(Intent(this, CreateDonationActivity::class.java))
        }

        binding.btnPending.performClick()
    }

    override fun onResume() {
        super.onResume()
        // This check is now crucial
        if (donorId == null) {
            // If the donor ID is missing, show an error and do not fetch data.
            showErrorState()
        } else {
            // Only fetch data if we have an ID (e.g., from Signup flow)
            fetchDonationsForDonor()
        }
    }

    // NEW FUNCTION to display an error
    private fun showErrorState() {
        binding.rvPending.visibility = View.GONE
        binding.rvApproved.visibility = View.GONE
        // You should add a TextView with this ID to your donor.xml layout
        // binding.tvError.visibility = View.VISIBLE
        // binding.tvError.text = "Could not load donor data: User ID is missing from login response."
        Toast.makeText(this, "Could not load data: User ID is missing.", Toast.LENGTH_LONG).show()
    }

    private fun fetchDonationsForDonor() {
        // This function will now only run if donorId is not null.
        donorId?.let { id ->
            val request = UserIdRequest(id)
            RetrofitInstance.apiInterface.getAllDonationsById(request).enqueue(object : Callback<List<Donation>> {
                override fun onResponse(call: Call<List<Donation>>, response: Response<List<Donation>>) {
                    if (response.isSuccessful) {
                        val allDonations = response.body() ?: emptyList()
                        val pending = allDonations.filter { it.state == "pending" }
                        val approved = allDonations.filter { it.state == "approved" }
                        pendingAdapter.submitList(pending)
                        approvedAdapter.submitList(approved)
                    } else {
                        showToast("Failed to load donations")
                    }
                }
                override fun onFailure(call: Call<List<Donation>>, t: Throwable) {
                    showToast("Error: ${t.message}")
                }
            })
        }
    }

    private fun setupRecyclerViews() {
        pendingAdapter = DonationAdapter(DonationAdapter.UserType.DONOR, this)
        binding.rvPending.apply {
            layoutManager = LinearLayoutManager(this@DonorActivity)
            adapter = pendingAdapter
        }

        approvedAdapter = DonationAdapter(DonationAdapter.UserType.DONOR, this)
        binding.rvApproved.apply {
            layoutManager = LinearLayoutManager(this@DonorActivity)
            adapter = approvedAdapter
        }
    }

    private fun setupToggleButtons() {
        binding.btnPending.setOnClickListener {
            toggleView(isPendingVisible = true)
            fetchDonationsForDonor()
        }
        binding.btnApproved.setOnClickListener {
            toggleView(isPendingVisible = false)
            fetchDonationsForDonor()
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

    override fun onItemClick(donation: Donation) {
        val intent = Intent(this, DetailsActivity::class.java)
        intent.putExtra("DONATION_ID", donation.id)
        startActivity(intent)
    }

    // These actions are for Admins, so the implementation is empty for Donors.
    override fun onApproveClick(donation: Donation) {}
    override fun onRejectClick(donation: Donation) {}

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}