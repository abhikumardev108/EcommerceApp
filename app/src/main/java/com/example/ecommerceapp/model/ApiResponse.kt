package com.example.ecommerceapp.model

import com.google.gson.annotations.SerializedName


data class PostResponseWrapper(
    val statusCode: Int? = 0,
    val statusMessage: String? = "",
    val errorMessage: String? = "",
    @SerializedName("result")
    val result: List<PostResponseItems>?
)