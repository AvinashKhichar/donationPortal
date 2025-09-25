package com.surplusfood.data

import com.google.gson.annotations.SerializedName

data class Donation(
    @SerializedName("_id") val id: String,
    val userId: String,
    val name: String,
    val description: String,
    val state: String,
    val location: String,
    val quantity: Int,
    val leftQuantity: Int? = null
)