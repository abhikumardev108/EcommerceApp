package com.example.ecommerceapp.roomdb

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "product_table")
data class Product(

    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val productId: Int,
    val productTitle: String,
    val productShortDescription: String,
    val productVolumePerKg: Int?,
    val productVolumePerLtr: Int?,
    val productPriceKg: Int = 0,
    val productPriceLtr: Int = 0,
    val productCount: Int,
    val productImageUrl: String
)