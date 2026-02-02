package com.example.doan6.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.doan6.Models.Product
import com.example.doan6.Network.*
import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SanPhamViewModel : ViewModel() {
    private val _product = MutableLiveData<Product?>()
    val product: LiveData<Product?> = _product

    fun getDetail(id: Int) {
        // Gọi API lấy chi tiết sản phẩm dựa trên ID
        RetrofitClient.instance.getProductDetail(id).enqueue(object : Callback<LaravelResponse<Product>> {
            override fun onResponse(call: Call<LaravelResponse<Product>>, response: Response<LaravelResponse<Product>>) {
                if (response.isSuccessful) {
                    // postValue giúp cập nhật dữ liệu an toàn từ background thread
                    _product.postValue(response.body()?.data)
                } else {
                    Log.e("API_DETAIL", "Lỗi: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<LaravelResponse<Product>>, t: Throwable) {
                Log.e("API_DETAIL", "Thất bại: ${t.message}")
                _product.postValue(null)
            }
        })
    }
}