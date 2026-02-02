package com.example.doan6.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.doan6.Models.MainCategory
import com.example.doan6.Models.SubCategory
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
class CategoryViewModel : ViewModel() {
    private val _mainCategories = MutableLiveData<List<MainCategory>>()
    val mainCategories: LiveData<List<MainCategory>> = _mainCategories

    private val _selectedSubCategories = MutableLiveData<List<SubCategory>>()
    val selectedSubCategories: LiveData<List<SubCategory>> = _selectedSubCategories

    private var allBrands = listOf<SubCategory>()

    fun fetchData() {
        // 1. Lấy Danh mục
        RetrofitClient.instance.getCategories().enqueue(object : Callback<LaravelResponse<List<MainCategory>>> {
            override fun onResponse(call: Call<LaravelResponse<List<MainCategory>>>, response: Response<LaravelResponse<List<MainCategory>>>) {
                if (response.isSuccessful) {
                    val list = response.body()?.data ?: emptyList()
                    _mainCategories.postValue(list)
                    fetchBrands(list.firstOrNull()) // Tải thương hiệu sau khi có danh mục
                }
            }
            override fun onFailure(call: Call<LaravelResponse<List<MainCategory>>>, t: Throwable) {}
        })
    }

    private fun fetchBrands(defaultCat: MainCategory?) {
        RetrofitClient.instance.getBrands().enqueue(object : Callback<LaravelResponse<List<SubCategory>>> {
            override fun onResponse(call: Call<LaravelResponse<List<SubCategory>>>, response: Response<LaravelResponse<List<SubCategory>>>) {
                if (response.isSuccessful) {
                    allBrands = response.body()?.data ?: emptyList()
                    defaultCat?.let { selectCategory(it) } // Mặc định lọc cho mục đầu tiên
                }
            }
            override fun onFailure(call: Call<LaravelResponse<List<SubCategory>>>, t: Throwable) {}
        })
    }

    fun selectCategory(mainCat: MainCategory) {
        // Lọc dựa trên cột MaDanhMuc bạn vừa thêm
        val filtered = allBrands.filter { it.MaDanhMuc == mainCat.MaDanhMuc }
        _selectedSubCategories.postValue(filtered)
    }
}