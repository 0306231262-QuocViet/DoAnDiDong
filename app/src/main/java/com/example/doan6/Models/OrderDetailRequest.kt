package com.example.doan6.Models

data class OrderDetailRequest(
    val MaBTSP: Int, // Laravel yêu cầu MaBTSP
    val SLMua: Int   // Laravel yêu cầu SLMua
    // GiaMua: Không cần gửi vì Backend tự lấy từ DB để bảo mật
)