// In file: com/surplusfood/data/SignUpResponse.kt

package com.surplusfood.data

import com.google.gson.annotations.SerializedName

data class SignUpResponse(
    @SerializedName("_id", alternate = ["userId"])
    val id: String?, // Ensure this is nullable

    val name: String?,
    val email: String?,

    // Role might be missing from the login response, so it must be nullable
    val role: String?
)