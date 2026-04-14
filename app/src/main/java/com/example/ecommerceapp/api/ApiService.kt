package com.example.ecommerceapp.api

import com.example.ecommerceapp.model.PostResponseItems
import com.example.ecommerceapp.model.PostResponseWrapper
import retrofit2.http.GET

interface ApiService {

    // url = https://demo9963905.mockable.io/customer_login
//
//    @GET("customer_login")
//    suspend fun login(): LoginDetailsItem



    @GET("get_items")
    suspend fun getData(): PostResponseWrapper
}