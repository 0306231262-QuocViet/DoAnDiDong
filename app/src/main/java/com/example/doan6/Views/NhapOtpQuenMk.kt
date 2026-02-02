package com.example.doan6.Views

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NhapOtpQuenMk : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nhap_otp_quen_mk)

        // 1. Lấy Email từ Intent (do trang EmailQuenMatKhau gửi sang)
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""

        // 2. Ánh xạ các View
        val edtOtp = findViewById<EditText>(R.id.edtOtp)
        val btnVerify = findViewById<Button>(R.id.btnVerify)
        val tvResend = findViewById<TextView>(R.id.tvResend)
        val btnQuayLai = findViewById<ImageButton>(R.id.btnBack)
        btnQuayLai.setOnClickListener {
            finish()
        }
        // 3. Xử lý nút XÁC NHẬN
        btnVerify.setOnClickListener {
            val otpCode = edtOtp.text.toString().trim()

            if (otpCode.length < 4) {
                Toast.makeText(this, "Vui lòng nhập đủ mã OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Chuyển sang trang đặt mật khẩu mới, mang theo cả Email và OTP
            val intent = Intent(this, XacNhanMatKhauMoi::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            intent.putExtra("OTP_CODE", otpCode)
            startActivity(intent)
        }

        // 4. Xử lý nút GỬI LẠI MÃ (Resend OTP)
        tvResend.setOnClickListener {
            val request = mapOf("email" to userEmail)

            // Gọi lại API forgot-password để PHP gửi mail mới
            RetrofitClient.instance.forgotPassword(request).enqueue(object : Callback<Map<String, String>> {
                override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@NhapOtpQuenMk, "Mã mới đã được gửi!", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                    Toast.makeText(this@NhapOtpQuenMk, "Lỗi kết nối!", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}