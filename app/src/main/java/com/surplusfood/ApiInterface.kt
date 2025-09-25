package com.surplusfood


import com.surplusfood.data.CreateDonation
import com.surplusfood.data.Donation
import com.surplusfood.data.LoginRequest
import com.surplusfood.data.MessageResponse
import com.surplusfood.data.ProductIdRequest
import com.surplusfood.data.RequestIdRequest
import com.surplusfood.data.SignUpResponse
import com.surplusfood.data.User
import com.surplusfood.data.UserIdRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT

interface ApiInterface {

    // --- Authentication ---
    @POST("auth/signup")
    fun registerUser(@Body request: User): Call<SignUpResponse> // Use flexible AuthResponse

    @POST("auth/login")
    fun loginUser(@Body request: LoginRequest): Call<SignUpResponse> // Use flexible AuthResponse


    // --- Donor-side Actions ---
    @POST("donner/create")
    fun createDonation(@Body request: CreateDonation): Call<MessageResponse>

    @GET("donner/pending")
    fun getPendingDonations(): Call<List<Donation>>

    @GET("donner/approved")
    fun getApprovedDonations(): Call<List<Donation>>

    @POST("donner/byId")
    fun getAllDonationsById(@Body request: UserIdRequest): Call<List<Donation>> // Added @Body annotation

    @POST("donner/product")
    fun getDonationByProductId(@Body request: UserIdRequest): Call<Donation>


    // --- Admin-side Actions ---
    @GET("donner/all")
    fun getAllDonations(): Call<List<Donation>>

    @PUT("donner/update")
    fun approveDonation(@Body request: ProductIdRequest): Call<MessageResponse>

    @HTTP(method = "DELETE", path = "donner/delete", hasBody = true)
    fun deleteDonation(@Body request: ProductIdRequest): Call<MessageResponse>


    // --- Receiver-side Actions ---
    @GET("donner/approved")
    fun getAvailableDonations(): Call<List<Donation>>

    @POST("receiver/data")
    fun getDonationDetails(@Body request: RequestIdRequest): Call<Donation>

    // REMOVED: Redundant updateDonation function. 'approveDonation' is used instead.
}