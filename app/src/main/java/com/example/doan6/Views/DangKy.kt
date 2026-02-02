package com.example.doan6.Views

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doan6.R
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class DangKy : AppCompatActivity() {
    // Ánh xạ View
    private lateinit var edtHoTen: EditText
    private lateinit var edtSdt: EditText
    private lateinit var edtEmail: EditText
    private lateinit var rbNam: RadioButton
    private lateinit var edtMatKhau: EditText
    private lateinit var edtXacNhan: EditText
    private lateinit var btnDangKy: Button
    private lateinit var btnQuayLai: Button

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dang_ky)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initViews()
        btnQuayLai.setOnClickListener { finish() }
        btnDangKy.setOnClickListener { handleRegister() }
    }
    private fun initViews() {
        edtHoTen = findViewById(R.id.txthotendangki)
        edtSdt = findViewById(R.id.txtsodtdangki)
        edtEmail = findViewById(R.id.txtgmaildangki)
        rbNam = findViewById(R.id.btngioitnam)
        edtMatKhau = findViewById(R.id.txtmatkhaudangki)
        edtXacNhan = findViewById(R.id.txtnhaplaimkdk)
        btnDangKy = findViewById(R.id.btndangki)
        btnQuayLai = findViewById(R.id.btnquaylai)
    }

    private fun handleRegister() {
        val hoTen = edtHoTen.text.toString().trim()
        val sdt = edtSdt.text.toString().trim() // Đây là MaNguoiDung
        val email = edtEmail.text.toString().trim()
        val matKhau = edtMatKhau.text.toString()
        val xacNhan = edtXacNhan.text.toString()
        val gioiTinh = if (rbNam.isChecked) 1 else 0 // Nam = 1, Nữ = 0

        // 1. Kiểm tra nhập liệu tại App
        if (hoTen.isEmpty() || sdt.isEmpty() || email.isEmpty() || matKhau.isEmpty()) {
            showToast("Vui lòng nhập đầy đủ thông tin")
            return
        }

        if (matKhau != xacNhan) {
            showToast("Mật khẩu xác nhận không khớp")
            return
        }

        // 2. Tạo JSON Request
        val json = JSONObject().apply {
            put("MaNguoiDung", sdt)
            put("HoTen", hoTen)
            put("Email", email)
            put("MatKhau", matKhau)
            put("GioiTinh", gioiTinh)
        }

        val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("http://10.0.2.2:8000/api/register")
            .addHeader("Accept", "application/json") // CỰC KỲ QUAN TRỌNG
            .post(body)
            .build()

        // 3. Gửi Request
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { showToast("Lỗi kết nối Server!") }
            }

            override fun onResponse(call: Call, response: Response) {
                val code = response.code
                runOnUiThread {
                    when (code) {
                        201 -> {
                            showToast("Đăng ký thành công!")
                            // Chuyển về màn hình đăng nhập
                            startActivity(Intent(this@DangKy, DangNhap::class.java))
                            finish()
                        }
                        422 -> {
                            // Laravel trả về 422 khi trùng unique MaNguoiDung/Email
                            showToast("Số điện thoại hoặc Email đã tồn tại!")
                        }
                        else -> showToast("Lỗi hệ thống: $code")
                    }
                }
            }
        })
    }
    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}