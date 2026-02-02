package com.example.doan6.Views

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doan6.R
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.io.IOException

class DangNhap : AppCompatActivity() {
    private lateinit var textsdt: EditText
    private lateinit var textmatkh: EditText
    private lateinit var btnlogin: Button

    // Khởi tạo OkHttpClient để gọi API
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dang_nhap)

        // Xử lý Padding cho hệ thống (Edge-to-Edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Ánh xạ các View từ XML
        textsdt = findViewById(R.id.txtsodt)
        textmatkh = findViewById(R.id.txtmatkhahu)
        btnlogin = findViewById(R.id.btndangnhap)
        val textdk = findViewById<TextView>(R.id.txtdangkitaikhoang)
        val textquenmk = findViewById<TextView>(R.id.txtquenmk)

        // 2. Thiết lập sự kiện nhấn nút Đăng nhập
        btnlogin.setOnClickListener {
            login()
        }
        // 3. Thiết lập văn bản "Đăng ký ngay" có thể nhấn được
        setupRegisterLink(textdk)
        // 4. Thiết lập văn bản "Quên mật khẩu" có thể nhấn được
        setupForgotPasswordLink(textquenmk)
    }

    private fun setupRegisterLink(textView: TextView) {
        val fullText = "Bạn chưa có tài khoản? Đăng ký ngay"
        val spannable = SpannableString(fullText)
        val start = fullText.indexOf("Đăng ký ngay")
        val end = start + "Đăng ký ngay".length

        if (start != -1) {
            spannable.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) {
                    // Chuyển sang màn hình Đăng ký
                    startActivity(Intent(this@DangNhap, DangKy::class.java))
                }
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.color = Color.RED
                    ds.isUnderlineText = false
                    ds.isFakeBoldText = true // Làm đậm chữ
                }
            }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        textView.text = spannable
        textView.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun setupForgotPasswordLink(textView: TextView) {
        val textmk = "Quên mật khẩu ?"
        val spannable_mk = SpannableString(textmk)

        spannable_mk.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                // MỞ KHÓA VÀ SỬA TÊN LỚP TẠI ĐÂY
                val intent = Intent(this@DangNhap, EmailQuenMatKhau::class.java)
                startActivity(intent)
            }
            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.RED
                ds.isUnderlineText = false
                ds.isFakeBoldText = true
            }
        }, 0, textmk.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        textView.text = spannable_mk
        textView.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun login() {
        val sdt = textsdt.text.toString().trim()
        val mk = textmatkh.text.toString().trim()

        // Kiểm tra dữ liệu đầu vào
        if (sdt.isEmpty() || mk.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            return
        }

        // Tạo gói dữ liệu JSON để gửi lên Server Laravel
        val json = JSONObject()
        json.put("MaNguoiDung", sdt)
        json.put("MatKhau", mk)

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaType(),
            json.toString()
        )

        // Xây dựng Request
        val request = Request.Builder()
            .url("http://10.0.2.2:8000/api/login") // Địa chỉ IP mặc định của máy ảo Android kết nối đến Localhost
            .post(body)
            .build()

        // Thực hiện gọi API không đồng bộ (Async)
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@DangNhap, "Lỗi kết nối Server", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val result = response.body?.string()
                runOnUiThread {
                    if (response.code == 200) {
                        try {
                            val jsonRes = JSONObject(result!!)

                            // 1. Lấy Token
                            val token = jsonRes.optString("access_token", "")

                            // 2. Lấy thông tin User từ JSON trả về (Giả sử Server trả về object "user")
                            // Nếu server trả về các key khác như 'name', 'phone' thì bạn sửa lại cho đúng
                            val userObj = jsonRes.optJSONObject("user")
                            val userName = userObj?.optString("TenNguoiDung", "Thành viên") ?: "Thành viên"
                            val userPhone = userObj?.optString("SoDienThoai", sdt) ?: sdt

                            // 3. LƯU VÀO SHAREDPREFERENCES (Phần Editor bạn cần)
                            val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
                            val editor = pref.edit()
                            editor.putString("TOKEN", token)
                            editor.putString("USER_NAME", userName)   // Lưu tên để ThanhToan.kt lấy ra
                            editor.putString("USER_PHONE", userPhone) // Lưu SĐT để ThanhToan.kt lấy ra
                            editor.apply()

                            Toast.makeText(this@DangNhap, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()

                            // 4. Chuyển màn hình
                            val intent = Intent(this@DangNhap, TrangChu::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()

                        } catch (e: Exception) {
                            Toast.makeText(this@DangNhap, "Lỗi xử lý dữ liệu: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else if (response.code == 401) {
                        Toast.makeText(this@DangNhap, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@DangNhap, "Lỗi Server: ${response.code}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}