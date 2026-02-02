package com.example.doan6.Views

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmailQuenMatKhau : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_email_quen_mat_khau)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Ánh xạ View theo đúng XML mới nhất
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val btnSendOtp = findViewById<Button>(R.id.btnSendOtp)
        val btnQuayLai = findViewById<ImageButton>(R.id.btnBack)
        btnQuayLai.setOnClickListener {
            finish()
        }
        // 2. Lấy instance để gọi API
        val apiService = RetrofitClient.instance

        // 3. Xử lý khi nhấn nút "TIẾP THEO"
        btnSendOtp.setOnClickListener {
            val emailText = edtEmail.text.toString().trim()

            // Kiểm tra rỗng trước khi gửi
            if (emailText.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email của bạn", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Tạo dữ liệu gửi lên (Key phải khớp với $request->email trong PHP)
            val request = mapOf("email" to emailText)

            // Gọi API gửi OTP
            apiService.forgotPassword(request).enqueue(object : Callback<Map<String, String>> {
                override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                    if (response.isSuccessful) {
                        // Thành công: PHP đã gửi mail và lưu OTP vào database
                        Toast.makeText(this@EmailQuenMatKhau, "Mã OTP đã được gửi vào Email!", Toast.LENGTH_SHORT).show()

                        // Chuyển sang trang Nhập OTP và mang theo Email để dùng ở bước cuối
                        val intent = Intent(this@EmailQuenMatKhau, NhapOtpQuenMk::class.java)
                        intent.putExtra("USER_EMAIL", emailText)
                        startActivity(intent)
                    } else {
                        // Lỗi: Thường do Email không có trong bảng NguoiDung
                        Toast.makeText(this@EmailQuenMatKhau, "Email không tồn tại trong hệ thống!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                    // Lỗi mạng hoặc sai địa chỉ IP (10.0.2.2)
                    Toast.makeText(this@EmailQuenMatKhau, "Lỗi kết nối server: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}