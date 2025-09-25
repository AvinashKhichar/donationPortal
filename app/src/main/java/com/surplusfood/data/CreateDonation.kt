package com.surplusfood.data

data class CreateDonation(
    val userId: String,
    val name: String,
    val description: String,
    val location: String,
    val quantity: String
)
