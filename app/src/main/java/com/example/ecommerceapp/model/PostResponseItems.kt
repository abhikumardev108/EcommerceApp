package com.example.ecommerceapp.model

import com.google.gson.annotations.SerializedName


data class PostResponseItems(

    val id: Int = 0,
    val name: String = "",
    val description: String = "",

    @SerializedName("short_description")
    val shortDescription: String = "",

    @SerializedName("full_description")
    val fullDescription: String = "",

    @SerializedName("quantity_left")
    val quantityLeft: Int = 0,

    @SerializedName("price_per_kg")
    val pricePerKg: Int = 0,

    @SerializedName("price_per_liter")
//    val pricePerLiter: Int? =0, // Make nullable if it might be missing

    val pricePerLiter: Int = 0,
    @SerializedName("image_url")
    val imageUrl: String = ""
)