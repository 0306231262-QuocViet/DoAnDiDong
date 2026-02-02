    package com.example.doan6.Views

    import android.content.Intent
    import android.os.Bundle
    import android.widget.Button
    import android.widget.EditText
    import android.widget.ImageButton
    import android.widget.Toast
    import androidx.appcompat.app.AppCompatActivity
    import com.example.doan6.Network.RetrofitClient
    import com.example.doan6.R
    import retrofit2.Call
    import retrofit2.Callback
    import retrofit2.Response

    class XacNhanMatKhauMoi : AppCompatActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_xac_nhan_mat_khau_moi)

            // 1. Nhận dữ liệu từ các bước trước
            val email = intent.getStringExtra("USER_EMAIL") ?: ""
            val otp = intent.getStringExtra("OTP_CODE") ?: ""
            val btnQuayLai = findViewById<ImageButton>(R.id.btnBack)
            btnQuayLai.setOnClickListener {
                finish()
            }
            // 2. Ánh xạ View
            val edtNewPass = findViewById<EditText>(R.id.edtNewPassword)
            val edtConfirmPass = findViewById<EditText>(R.id.edtConfirmPassword)
            val btnConfirm = findViewById<Button>(R.id.btnConfirm)

            btnConfirm.setOnClickListener {
                val newPassword = edtNewPass.text.toString().trim()
                val confirmPassword = edtConfirmPass.text.toString().trim()

                // 3. Kiểm tra logic mật khẩu
                if (newPassword.length < 6) {
                    Toast.makeText(this, "Mật khẩu phải từ 6 ký tự trở lên", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (newPassword != confirmPassword) {
                    Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // 4. Chuẩn bị dữ liệu gửi lên PHP (Key phải khớp hoàn toàn với PHP)
                val request = mapOf(
                    "email" to email,
                    "otp_code" to otp,
                    "new_password" to newPassword
                )

                // 5. Gọi API resetPassword
                RetrofitClient.instance.resetPassword(request).enqueue(object : Callback<Map<String, String>> {
                    override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                        if (response.isSuccessful) {
                            // Thành công: PHP đã Hash mật khẩu và cập nhật bảng nguoidung
                            Toast.makeText(this@XacNhanMatKhauMoi, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show()

                            // Chuyển về màn hình Đăng nhập (thay LoginActivity bằng tên file của bạn)
                            val intent = Intent(this@XacNhanMatKhauMoi, TrangChu::class.java)
                            // Có Đăng nhập thì gắn lại -----------------------we-ưdgd
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        } else {
                            // Thất bại: Thường do OTP sai hoặc đã hết hạn (quá 15 phút)
                            Toast.makeText(this@XacNhanMatKhauMoi, "Lỗi: Mã OTP không đúng hoặc hết hạn!", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                        Toast.makeText(this@XacNhanMatKhauMoi, "Lỗi kết nối server!", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
    }