package com.example.doan6.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.doan6.Models.Product
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TimKiemViewModel : ViewModel() {
    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    fun search(query: String) {
        if (query.length < 1) return // Tránh tìm kiếm khi chuỗi quá ngắn

        RetrofitClient.instance.searchProducts(query).enqueue(object : Callback<LaravelResponse<List<Product>>> {
            override fun onResponse(call: Call<LaravelResponse<List<Product>>>, response: Response<LaravelResponse<List<Product>>>) {
                if (response.isSuccessful) {
                    // Lấy mảng 'data' từ JSON kết quả
                    _products.postValue(response.body()?.data ?: emptyList())
                }
            }
            override fun onFailure(call: Call<LaravelResponse<List<Product>>>, t: Throwable) {
                _products.postValue(emptyList())
            }
        })
    }
}