// In file: com/surplusfood/activity/ReceiverActivity.kt

package com.surplusfood.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.surplusfood.RetrofitInstance
import com.surplusfood.SessionManager
import com.surplusfood.adapter.ReceiverAdapter
import com.surplusfood.data.Donation
import com.surplusfood.databinding.ReceiverBinding // Use ViewBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReceiverActivity : AppCompatActivity(), ReceiverAdapter.OnItemClickListener {

    private lateinit var binding: ReceiverBinding
    private lateinit var receiverAdapter: ReceiverAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        sessionManager.checkLogin() // Ensures user is logged in

        binding = ReceiverBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogout.setOnClickListener {
            sessionManager.logoutUser()
            finish() // Close this activity
        }

        setupRecyclerView()
        fetchAvailableFood()
    }

    private fun setupRecyclerView() {
        receiverAdapter = ReceiverAdapter(this)
        binding.rvAvailable.apply {
            layoutManager = LinearLayoutManager(this@ReceiverActivity)
            adapter = receiverAdapter
        }
    }

    private fun fetchAvailableFood() {
        RetrofitInstance.apiInterface.getAvailableDonations().enqueue(object : Callback<List<Donation>> {
            override fun onResponse(call: Call<List<Donation>>, response: Response<List<Donation>>) {
                if (response.isSuccessful) {
                    receiverAdapter.submitList(response.body() ?: emptyList())
                } else {
                    showToast("Failed to load available food")
                }
            }

            override fun onFailure(call: Call<List<Donation>>, t: Throwable) {
                showToast("Error: ${t.message}")
            }
        })
    }

    override fun onItemClick(donationId: String) {
        // Navigate to DetailsActivity, passing the ID of the clicked item
        val intent = Intent(this, DetailsActivity::class.java).apply {
            putExtra("DONATION_ID", donationId)
        }
        startActivity(intent)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}