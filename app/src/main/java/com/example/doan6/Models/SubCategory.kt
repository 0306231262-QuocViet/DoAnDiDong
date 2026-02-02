package com.example.doan6.Models

data class SubCategory(
    val MaThuongHieu: Int,
    val TenThuongHieu: String,
    val LogoThuongHieu: String?,
    val MaDanhMuc: Int // Dùng để lọc thương hiệu theo danh mục
)