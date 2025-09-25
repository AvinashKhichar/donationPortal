// Create this new file: com/surplusfood/RegisterFragment.kt
// This replaces Register.kt

package com.surplusfood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.surplusfood.data.SignUpResponse
import com.surplusfood.data.User
import com.surplusfood.databinding.RegisterBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterFragment : Fragment() {
    private lateinit var binding: RegisterBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = RegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.RegisterButton.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {
        // (The logic inside this function is the same as your Register activity)
        val firstName = binding.name.text.toString().trim()
        val userName = binding.UserName.text.toString().trim()
        val email = binding.email.text.toString().trim()
        val password = binding.pass.text.toString().trim()
        val confirmPassword = binding.confirmpass.text.toString().trim()
        val role = binding.spinnerRole.selectedItem.toString()

        if (firstName.isEmpty() || userName.isEmpty() || email.isEmpty() || password.isEmpty() || role == "Select Role") {
            Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }
        if (password != confirmPassword) {
            Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        val request = User(firstName, userName, email, password, confirmPassword, role)
        RetrofitInstance.apiInterface.registerUser(request).enqueue(object : Callback<SignUpResponse> {
            override fun onResponse(call: Call<SignUpResponse>, response: Response<SignUpResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Registration successful!", Toast.LENGTH_LONG).show()
                    // Navigate to the login screen after successful registration
                    findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
                } else {
                    Toast.makeText(requireContext(), "Registration failed. User might already exist.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<SignUpResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "Network error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}