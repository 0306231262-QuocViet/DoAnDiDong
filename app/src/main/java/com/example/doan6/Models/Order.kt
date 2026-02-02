package com.example.doan6.Models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Order(
    val MaDonHang: Int,
    val MaNguoiDung: String,
    val DiaChiDatHang: String,
    val PhuongThucTT: Int,
    val TongTienDatHang: Double,
    val TrangThai: Int,
    val NgayDatHang: String,
    @SerializedName("chi_tiet") val chiTiet: List<OrderDetail>?
) : Serializable

data class OrderDetail(
    val MaCTDH: Int,
    val MaDonHang: Int,
    val MaBTSP: Int,
    val SLMua: Int,
    val GiaMua: Double,
    @SerializedName("bien_the") val bienThe: BienTheSanPham?
) : Serializable