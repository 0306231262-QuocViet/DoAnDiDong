package com.example.doan6.Network

import com.example.doan6.Models.Product

data class LaravelResponse<T>(
    val data: T?,
    val message: String
)

data class PaginatedResponse<T>(
    val current_page: Int,
    val data: List<T>, // Dữ liệu thật nằm ở đây
    val last_page: Int,
    val per_page: Int,
    val total: Int
)