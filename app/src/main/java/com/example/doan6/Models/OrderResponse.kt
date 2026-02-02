package com.example.doan6.Models

data class OrderResponse(
    val success: Boolean,       // Trạng thái: true (thành công) / false (thất bại)
    val message: String,        // Thông báo từ server: "Đặt hàng thành công" hoặc lỗi
    val maDonHang: Int? = null  // Mã đơn hàng vừa tạo (có thể null nếu lỗi)
)