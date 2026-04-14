package com.example.ecommerceapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.model.CartItem
import com.example.ecommerceapp.model.PostResponseItems
import com.example.ecommerceapp.roomdb.Product
import com.example.ecommerceapp.roomdb.ProductDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class CartViewModel @Inject constructor(private val productDao: ProductDao) : ViewModel() {


    val cartItems: StateFlow<List<CartItem>> = productDao.getAllProducts()
        .map { productList ->
            productList.map { product ->
                // Conversion of database Entity back to UI Model.
                CartItem(
                    quantity = product.productCount,
                    post = PostResponseItems(
                        id = product.productId,
                        name = product.productTitle,
                        shortDescription = product.productShortDescription,
                        pricePerKg = product.productPriceKg,
                        pricePerLiter = product.productPriceLtr,
                        imageUrl = product.productImageUrl,
                        // Default values for fields not stored in DB
                        quantityLeft = 0,
                    )
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList() // Initial state while loading from DB
        )


    // add items to cart (save to database)
    fun addItemToCart(post: PostResponseItems) {
        viewModelScope.launch {
            val currentList = cartItems.value
            val existingItem = currentList.find { it.post.id == post.id }

            val currentQty = existingItem?.quantity ?: 0

            // If the cart quantity is already equal to or greater than available quantity, then stop adding items inside that.
            if (currentQty >= post.quantityLeft) {
                Log.d("MaxQuantity", "Max stock reached for ${post.name}")
                return@launch
            }

            // 2. Calculate new quantity
            val newQuantity = currentQty + 1


            // Convert UI Model -> DB Entity
            val productEntity = Product(
                id = post.id,
                productId = post.id,
                productTitle = post.name,
                productShortDescription = post.shortDescription,
                productPriceKg = post.pricePerKg ?: 0,
                productPriceLtr = post.pricePerLiter ?: 0,
                productVolumePerKg = post.pricePerKg ?: 0,
                productVolumePerLtr = post.pricePerLiter ?: 0,
                productImageUrl = post.imageUrl,
                productCount = newQuantity
            )
            productDao.upsertData(productEntity)
        }
    }



    fun removeItemFromCart(item: CartItem) {
        viewModelScope.launch {
            val productEntity = Product(
                id = item.post.id,
                productId = item.post.id,
                productTitle = item.post.name,
                productShortDescription = item.post.shortDescription,
                productPriceKg = item.post.pricePerKg ?: 0,
                productPriceLtr = item.post.pricePerLiter ?: 0,
                productVolumePerKg = item.post.pricePerKg ?: 0,
                productVolumePerLtr = item.post.pricePerLiter ?: 0,
                productImageUrl = item.post.imageUrl,
                productCount = item.quantity
            )


            if (item.quantity > 1) {
                // Decrease
                productDao.upsertData(productEntity.copy(productCount = item.quantity - 1))
            } else {
                // remove completely
                productDao.deleteData(productEntity)
            }
        }
    }


    // function to update or insert data inside the roomDB.
    private fun updateDb(item: CartItem) {
        viewModelScope.launch {
            val productEntity = Product(
                id = item.post.id,
                productId = item.post.id,
                productTitle = item.post.name,
                productShortDescription = item.post.shortDescription,
                productVolumePerKg = item.post.pricePerKg,
                productVolumePerLtr = item.post.pricePerLiter,
                productPriceKg = item.post.pricePerKg,
                productPriceLtr = item.post.pricePerLiter,
                productCount = item.post.quantityLeft,
                productImageUrl = item.post.imageUrl,
            )
            productDao.upsertData(productEntity)
        }
    }


    //  function to Delete data from RoomDB.
    private fun removeFromDb(item: CartItem) {
        viewModelScope.launch {
            val productEntity = Product(
                id = item.post.id,
                productId = item.post.id,
                productTitle = item.post.name,
                productShortDescription = item.post.shortDescription,
                productVolumePerKg = item.post.pricePerKg,
                productVolumePerLtr = item.post.pricePerLiter,
                productPriceKg = item.post.pricePerKg,
                productPriceLtr = item.post.pricePerLiter,
                productCount = item.post.quantityLeft,
                productImageUrl = item.post.imageUrl,
            )
            productDao.deleteData(productEntity)
        }
    }

}




