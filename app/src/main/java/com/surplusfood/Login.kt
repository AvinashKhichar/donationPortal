// In file: com/surplusfood/LoginFragment.kt

package com.surplusfood

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.surplusfood.data.SignUpResponse
import com.surplusfood.data.LoginRequest
import com.surplusfood.databinding.LoginBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginFragment : Fragment() {
    private lateinit var binding: LoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.LoginButton.setOnClickListener {
            loginUser()
        }
    }

    /**
     * Looks up the hardcoded User ID for a given username.
     * This is the workaround function.
     */
    private fun getHardcodedUserId(userName: String): String? {
        return when (userName) {
            // --- REPLACE THESE WITH YOUR ACTUAL DATA ---
            "abluu" -> "68d00cb9847886bacf82115c"
            "yatu" -> "68d469ff985e9e18335cd6f6"
            "AbluJI" -> "68d46f2bb8a38887fe7c9354"
            // --- END OF DATA TO REPLACE ---
            else -> null // Return null if the username is not in our hardcoded list
        }
    }

    private fun loginUser() {
        val userName = binding.UserName.text.toString().trim()
        val password = binding.pass.text.toString().trim()
        val roleFromSpinner = binding.spinnerRole.selectedItem.toString()

        if (userName.isEmpty() || password.isEmpty() || roleFromSpinner == "Select Role") {
            Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        val loginRequest = LoginRequest(userName, password, roleFromSpinner)

        RetrofitInstance.apiInterface.loginUser(loginRequest).enqueue(object : Callback<SignUpResponse> {
            override fun onResponse(call: Call<SignUpResponse>, response: Response<SignUpResponse>) {
                if (response.isSuccessful) {
                    val userResponse = response.body()

                    if (userResponse?.name != null) {
                        // Use the workaround to get the userId
                        var userId = userResponse.id // Get ID from response (for Signup flow)
                        if (userId == null && roleFromSpinner == "Donor") {
                            userId = getHardcodedUserId(userName) // If ID is null and role is Donor, try the hardcoded map
                        }

                        // Create the session
                        sessionManager.createLoginSession(
                            userId = userId,
                            name = userResponse.name,
                            role = roleFromSpinner
                        )

                        sessionManager.navigateToDashboard()
                        requireActivity().finish()
                    } else {
                        Toast.makeText(requireContext(), "Login failed: Invalid response from server.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "Login failed. Invalid credentials or role.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<SignUpResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "Network error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}