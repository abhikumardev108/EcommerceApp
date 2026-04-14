package com.example.ecommerceapp.viewmodel

import android.util.Log
import android.util.StringBuilderPrinter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.api.ApiService
import com.example.ecommerceapp.api.RetrofitInstance.apiService
import com.example.ecommerceapp.model.PostResponseItems
import com.example.ecommerceapp.roomdb.ProductDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PostViewModel @Inject constructor(
    private val apiService: ApiService,
) : ViewModel() {



    private val _posts = MutableStateFlow<List<PostResponseItems>>(emptyList())
    val posts: StateFlow<List<PostResponseItems>> = _posts

    private val _error = MutableStateFlow<String>("")
    val error: StateFlow<String> = _error

    // Loading state for UI
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private var searchJob: Job? = null

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredPosts: StateFlow<List<PostResponseItems>> =
        combine(
            _posts,
            _searchQuery
        ) { data, query ->  // data-> This parameter holds the latest value from the _posts flow. And query-> This parameter holds the latest value from the _searchQuery flow.
            if (query.isBlank()) {
                data  // original data
            } else {
                data.filter {
                    (it.name.contains(
                        query,
                        ignoreCase = true
                    )) || (it.shortDescription.contains(query, ignoreCase = true))
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    init {
        fetchData()   // as viewModel created, data fetching starts, so that it makes the loading fast.
    }


    fun fetchData() {
        Log.d("response:", "My_data")

        _isLoading.value = true

        Log.d("LOADING", "${_isLoading.value}")

        viewModelScope.launch {
            try {
                // Fetch all data at once
                val response = apiService.getData()

                val newItems = response.result ?: emptyList()

                Log.d("response:1", "$newItems")

                // Simply set the value
                _posts.value = newItems

            } catch (e: Exception) {
                Log.d("response:2", "${e.message}")
                _error.value = "Api Error ${e.message}?:Network Error!"
            } finally {
                _isLoading.value = false
            }
        }
    }



    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500)
            _posts.value = emptyList() // Clear old list

            fetchData()
        }
    }



    // ADD THIS FACTORY
    companion object {
        fun provideFactory(apiService: ApiService): ViewModelProvider.Factory = object :
            ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PostViewModel(apiService = apiService) as T
            }
        }
    }
}
