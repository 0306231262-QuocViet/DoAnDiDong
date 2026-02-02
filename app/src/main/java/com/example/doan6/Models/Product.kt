package com.example.doan6.Models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Product(
    val MaSP: Int,
    val TenSP: String,
    val GiaTien: Double,
    val MaHinhAnh: Int,
    // Các quan hệ
    @SerializedName("hinh_anh") val hinhAnh: HinhAnh? = null,
    @SerializedName("bien_the") val bienThe: List<BienTheSanPham>? = null,
    @SerializedName("danh_muc") val danhMuc: DanhMuc? = null,
    @SerializedName("thuong_hieu") val thuongHieu: ThuongHieu? = null,
    // Thuộc tính kỹ thuật
    val chipset: Chipset? = null,
    @SerializedName("kich_thuoc_m_h") val kichThuocMH: KichThuocMH? = null,
    @SerializedName("cong_nghe_m_h") val congNgheMH: CongNgheMH? = null,
    @SerializedName("do_phan_giai_m_h") val doPhanGiaiMH: DoPhanGiaiMH? = null,
    @SerializedName("tinh_nang_m_h") val tinhNangMH: TinhNangMH? = null,
    @SerializedName("loai_c_p_u") val loaiCPU: LoaiCPU? = null,
    @SerializedName("loai_phu_kien") val loaiPhuKien: LoaiPhuKien? = null
) : Serializable