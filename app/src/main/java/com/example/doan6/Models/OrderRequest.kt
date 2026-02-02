package com.example.doan6.Models

data class OrderRequest(
    val DiaChiDatHang: String, // Khớp với validate Laravel
    val PhuongThucTT: Int,     // Laravel yêu cầu integer (1: COD, 2: CK)
    val ChiTiet: List<OrderDetailRequest>
)