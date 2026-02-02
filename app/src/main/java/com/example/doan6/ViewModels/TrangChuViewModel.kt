package com.example.doan6.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.doan6.Models.Product
import com.example.doan6.Network.*
import com.example.doan6.R
import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TrangChuViewModel : ViewModel() {
    private val _banners = MutableLiveData<List<Int>>()
    val banners: LiveData<List<Int>> = _banners

    // 1. KHAI BÁO paginatedData để Activity quan sát được
    private val _paginatedData = MutableLiveData<PaginatedResponse<Product>>()
    val paginatedData: LiveData<PaginatedResponse<Product>> = _paginatedData

    init {
        loadBanners()
        fetchProducts(1) // Mặc định lấy trang 1
    }

    private fun loadBanners() {
        _banners.value = listOf(R.drawable.banner1, R.drawable.banner2, R.drawable.banner3)
    }

    // 2. SỬA: Thêm tham số 'page: Int' để hết lỗi "Too many arguments"
    fun fetchProducts(page: Int) {
        RetrofitClient.instance.getProducts(page).enqueue(object : Callback<LaravelResponse<PaginatedResponse<Product>>> {
            override fun onResponse(
                call: Call<LaravelResponse<PaginatedResponse<Product>>>,
                response: Response<LaravelResponse<PaginatedResponse<Product>>>
            ) {
                if (response.isSuccessful) {
                    // 3. SỬA LỖI: Kiểm tra null trước khi postValue để tránh lỗi "non-nullable value"
                    response.body()?.data?.let {
                        _paginatedData.postValue(it)
                    }
                } else {
                    Log.e("API_ERROR", "Lỗi HTTP: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<LaravelResponse<PaginatedResponse<Product>>>, t: Throwable) {
                Log.e("API_ERROR", "Thất bại: ${t.message}")
            }
        })
    }
}