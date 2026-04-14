package com.example.ecommerceapp.roomdb

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.ecommerceapp.model.CartItem
import kotlinx.coroutines.flow.Flow


@Dao
interface ProductDao {


    @Upsert   // insert + update
    suspend fun upsertData(product: Product)

    @Delete
    suspend fun deleteData(product: Product)

    // This Flow keeps the UI updated even after restart
    @Query("SELECT * FROM product_table")
    fun getAllProducts(): Flow<List<Product>>

}