package com.example.doan6.Models

import com.google.gson.annotations.SerializedName

data class UserData(
    @SerializedName("MaNguoiDung")
    val MaNguoiDung: String, // Đây chính là Số điện thoại

    @SerializedName("HoTen")
    val HoTen: String,

    @SerializedName("Email")
    val Email: String,

    @SerializedName("GioiTinh")
    val GioiTinh: Int // Trả về "Nam" hoặc "Nữ"
)