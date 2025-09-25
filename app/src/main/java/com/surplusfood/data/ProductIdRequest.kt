package com.surplusfood.data

import com.google.gson.annotations.SerializedName

data class ProductIdRequest(
    @SerializedName("proudctId")
    val productId: String
)