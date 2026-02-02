package com.example.doan6.Views

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doan6.Models.UserData
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import com.example.doan6.Utils.CartManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ManHinhCaNhan : AppCompatActivity() {

    private lateinit var tvHoTen: TextView
    private lateinit var tvSDT: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_man_hinh_ca_nhan)

        // Xử lý Padding cho hệ thống
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        // Cập nhật lại trạng thái mỗi khi người dùng quay lại màn hình này
        checkLoginStatus()
    }

    private fun initViews() {
        // Ánh xạ View chính từ XML
        tvHoTen = findViewById(R.id.tvHoTen)
        tvSDT = findViewById(R.id.tvSDT)
        val btnThongTinCaNhan = findViewById<MaterialButton>(R.id.btnThongTinCaNhan)
        val btnLichSuDonHang = findViewById<MaterialButton>(R.id.btnLichSuDonHang)
        val btnDangXuat = findViewById<MaterialButton>(R.id.btnDangXuat)
        val btnNotify = findViewById<ImageView>(R.id.btnNotify)

        btnThongTinCaNhan.setOnClickListener {
            startActivity(Intent(this, ThongTinCaNhan::class.java))
        }

        btnLichSuDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHang::class.java))
        }

        // Gọi hàm logout khi nhấn đăng xuất
        btnDangXuat.setOnClickListener {
            confirmLogout()
        }

        btnNotify.setOnClickListener {
            Toast.makeText(this, "Bạn không có thông báo mới", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkLoginStatus() {
        val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
        val token = pref.getString("TOKEN", "")

        if (token.isNullOrEmpty()) {
            tvHoTen.text = "Khách hàng"
            tvSDT.text = "Chưa đăng nhập"
            showLoginRequiredDialog()
        } else {
            // HIỂN THỊ TRƯỚC TỪ BỘ NHỚ (Để tránh hiện "Đang tải...")
            tvHoTen.text = pref.getString("USER_NAME", "Thành viên")
            tvSDT.text = pref.getString("USER_PHONE", "")

            // Cập nhật dữ liệu mới nhất từ Server
            fetchUserProfile("Bearer $token")
        }
    }

    private fun fetchUserProfile(token: String) {
        RetrofitClient.instance.getProfile(token).enqueue(object : Callback<LaravelResponse<UserData>> {
            override fun onResponse(call: Call<LaravelResponse<UserData>>, response: Response<LaravelResponse<UserData>>) {
                if (response.isSuccessful) {
                    val user = response.body()?.data
                    user?.let {
                        // Cập nhật UI và lưu lại vào bộ nhớ đệm
                        tvHoTen.text = it.HoTen
                        tvSDT.text = it.MaNguoiDung

                        val editor = getSharedPreferences("APP_DATA", MODE_PRIVATE).edit()
                        editor.putString("USER_NAME", it.HoTen)
                        editor.putString("USER_PHONE", it.MaNguoiDung)
                        editor.apply()
                    }
                } else if (response.code() == 401) {
                    // Token hết hạn
                    logout()
                }
            }

            override fun onFailure(call: Call<LaravelResponse<UserData>>, t: Throwable) {
                // Giữ nguyên dữ liệu cũ từ SharedPreferences nếu lỗi mạng
            }
        })
    }

    private fun showLoginRequiredDialog() {
        val view = layoutInflater.inflate(R.layout.layout_dialog_cells, null)
        val dialog = AlertDialog.Builder(this).setView(view).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        view.findViewById<ImageButton>(R.id.btnCloseDialog).setOnClickListener { dialog.dismiss() }

        view.findViewById<Button>(R.id.btnDialogRegister).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, DangKy::class.java))
        }

        view.findViewById<Button>(R.id.btnDialogLogin).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, DangNhap::class.java))
        }
        dialog.show()
    }

    private fun confirmLogout() {
        // 1. Nạp giao diện từ file layout_dialog_cells.xml
        val view = layoutInflater.inflate(R.layout.layout_dialog_cells, null)
        val dialog = AlertDialog.Builder(this).setView(view).create()
        // 2. Làm trong suốt nền để hiện đúng bo góc 20dp của CardView
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        // 3. Ánh xạ và thay đổi nội dung các View cho phù hợp với việc Đăng xuất
        val tvTitle = view.findViewById<TextView>(R.id.tvTitleCells)
        val tvMessage = view.findViewById<TextView>(R.id.tvCellsMessage)
        val btnHuy = view.findViewById<Button>(R.id.btnDialogRegister)
        val btnThoat = view.findViewById<Button>(R.id.btnDialogLogin)
        val btnClose = view.findViewById<ImageButton>(R.id.btnCloseDialog)
        tvTitle.text = "Xác nhận thoát" //
        tvMessage.text = "Bạn có chắc chắn muốn thoát tài khoản không?" //
        btnHuy.text = "Hủy"
        btnThoat.text = "Thoát"
        // 4. Xử lý sự kiện khi nhấn nút
        btnThoat.setOnClickListener {
            dialog.dismiss()
            logout() // Gọi hàm logout đã có sẵn của bạn để xóa dữ liệu
        }
        btnHuy.setOnClickListener {
            dialog.dismiss()
        }
        btnClose.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun logout() {
        // 1. Xóa sạch TOKEN và thông tin User
        val pref = getSharedPreferences("APP_DATA", Context.MODE_PRIVATE)
        pref.edit().clear().apply()

        // 2. Xóa giỏ hàng
        CartManager.clearCart(this)

        Toast.makeText(this, "Đã đăng xuất thành công!", Toast.LENGTH_SHORT).show()

        // 3. Chuyển về Đăng nhập và xóa Stack
        val intent = Intent(this, TrangChu::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        val searchBar = findViewById<View>(R.id.searchBar)

        searchBar.setOnClickListener { startActivity(Intent(this, TimKiem::class.java)) }
        bottomNav.selectedItemId = R.id.itTaiKhoan

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.itTrangChu -> {
                    startActivity(Intent(this, TrangChu::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.itDanhMuc -> {
                    startActivity(Intent(this, DanhMuc::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.itGioHang -> {
                    startActivity(Intent(this, GioHang::class.java))
                    true
                }
                R.id.itTaiKhoan -> true
                else -> false
            }
        }
    }
}