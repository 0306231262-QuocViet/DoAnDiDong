package com.example.doan6.Models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

// Những thứ mà cả Order và Product đều "dính" tới
data class BienTheSanPham(
    val MaBTSP: Int,
    val GiaSP: Double,
    val SLSP: Int,
    @SerializedName("mau_sac") val mauSac: MauSac? = null,
    @SerializedName("bo_nho") val boNho: BoNho? = null,
    @SerializedName("san_pham") val sanPham: Product? = null // Cần cho Order
) : Serializable

data class HinhAnh(val MaHinhAnh: Int, val DuongDanAnh: String) : Serializable
data class MauSac(val TenMauSac: String) : Serializable
data class BoNho(val DungLuong: String) : Serializable
data class DanhMuc(val TenDanhMuc: String) : Serializable
data class ThuongHieu(val TenThuongHieu: String) : Serializable

// Các thông số kỹ thuật (Dùng cho Product detail)
data class Chipset(val TenChipset: String) : Serializable
data class KichThuocMH(val TenKichThuoc: String) : Serializable
data class CongNgheMH(val TenCongNghe: String) : Serializable
data class DoPhanGiaiMH(val TenDoPhanGiai: String) : Serializable
data class TinhNangMH(val TenTinhNang: String) : Serializable
data class LoaiCPU(val TenLoaiCPU: String) : Serializable
data class LoaiPhuKien(val TenLoaiPhuKien: String) : Serializable