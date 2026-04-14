package com.example.ecommerceapp.di

import android.app.Application
import com.example.ecommerceapp.api.ApiService
import com.example.ecommerceapp.api.RetrofitInstance
import com.example.ecommerceapp.roomdb.ProductDao
import com.example.ecommerceapp.roomdb.ProductDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {


    // Provides retrofit
    @Provides
    @Singleton
    fun provideRetrofitInstance(): RetrofitInstance {
        return RetrofitInstance
    }

    // provides ApiService
    @Provides
    @Singleton
    fun provideApiService(retrofitInstance : RetrofitInstance): ApiService {
        return retrofitInstance.apiService
    }


    // Room DI
    @Provides
    @Singleton
    fun provideDatabase(app: Application): ProductDatabase {
        return ProductDatabase.getInstance(app)
    }

    @Provides
    @Singleton
    fun provideProductDao(db: ProductDatabase): ProductDao {
        return db.productDao
    }

}