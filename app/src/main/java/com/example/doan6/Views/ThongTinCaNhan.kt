package com.example.doan6.Views

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doan6.Models.UserData
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ThongTinCaNhan : AppCompatActivity() {

    private lateinit var edtName: EditText
    private lateinit var edtPhone: EditText
    private lateinit var edtEmail: EditText
    private lateinit var tvTopName: TextView
    private lateinit var rbMale: RadioButton
    private lateinit var rbFemale: RadioButton
    private lateinit var rgGender: RadioGroup
    private lateinit var btnUpdate: Button

    // Màu sắc định nghĩa
    private val colorActive = Color.parseColor("#D70018") // Đỏ rực
    private val colorInactive = Color.parseColor("#BDC3C7") // Xám

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_thong_tin_ca_nhan)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        fetchProfile()
        setupChangeListeners() // Thiết lập lắng nghe thay đổi

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
        btnUpdate.setOnClickListener { updateProfile() }
    }

    private fun initViews() {
        edtName = findViewById(R.id.edt_name)
        edtPhone = findViewById(R.id.edt_phone)
        edtEmail = findViewById(R.id.edt_email)
        tvTopName = findViewById(R.id.tv_top_name)
        rbMale = findViewById(R.id.rb_nam)
        rbFemale = findViewById(R.id.rb_nu)
        rgGender = findViewById(R.id.rg_gender)
        btnUpdate = findViewById(R.id.btn_update)

        updateButtonState(false) // Mặc định là màu xám
    }

    // 1. Hàm thay đổi trạng thái màu sắc của nút
    private fun updateButtonState(isActive: Boolean) {
        btnUpdate.backgroundTintList = ColorStateList.valueOf(if (isActive) colorActive else colorInactive)
        btnUpdate.isEnabled = isActive // Chỉ cho nhấn khi có thay đổi
    }

    // 2. Thiết lập lắng nghe thay đổi từ người dùng
    private fun setupChangeListeners() {
        // Lắng nghe khi gõ tên
        edtName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateButtonState(true)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Lắng nghe khi chọn lại giới tính
        rgGender.setOnCheckedChangeListener { _, _ ->
            updateButtonState(true)
        }
    }

    private fun fetchProfile() {
        val token = "Bearer " + getSharedPreferences("APP_DATA", MODE_PRIVATE).getString("TOKEN", "")
        RetrofitClient.instance.getProfile(token).enqueue(object : Callback<LaravelResponse<UserData>> {
            override fun onResponse(call: Call<LaravelResponse<UserData>>, response: Response<LaravelResponse<UserData>>) {
                if (response.isSuccessful) {
                    val user = response.body()?.data
                    user?.let {
                        tvTopName.text = it.HoTen.uppercase()
                        edtName.setText(it.HoTen)
                        edtPhone.setText(it.MaNguoiDung)
                        edtEmail.setText(it.Email ?: "")

                        if (it.GioiTinh == 1) rbMale.isChecked = true else rbFemale.isChecked = true

                        // Sau khi load dữ liệu xong, reset nút về màu xám
                        updateButtonState(false)
                    }
                }
            }
            override fun onFailure(call: Call<LaravelResponse<UserData>>, t: Throwable) {
                Toast.makeText(this@ThongTinCaNhan, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
            }
        })
    }
    private fun updateProfile() {
        val token = "Bearer " + getSharedPreferences("APP_DATA", MODE_PRIVATE).getString("TOKEN", "")
        val updateData = mutableMapOf<String, Any>()
        updateData["HoTen"] = edtName.text.toString().trim()
        updateData["GioiTinh"] = if (rbMale.isChecked) 1 else 0

        RetrofitClient.instance.updateProfile(token, updateData).enqueue(object : Callback<LaravelResponse<UserData>> {
            override fun onResponse(call: Call<LaravelResponse<UserData>>, response: Response<LaravelResponse<UserData>>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ThongTinCaNhan, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                    // Thành công: Nút quay lại màu xám
                    updateButtonState(false)
                    fetchProfile()
                }
            }
            override fun onFailure(call: Call<LaravelResponse<UserData>>, t: Throwable) {
                Toast.makeText(this@ThongTinCaNhan, "Lỗi cập nhật", Toast.LENGTH_SHORT).show()
            }
        })
    }

}