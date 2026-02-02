package com.example.doan6.Views

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doan6.Models.Order
import com.example.doan6.Models.UserData
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChiTietDonHang : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chi_tiet_don_hang)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val maDonHang = intent.getIntExtra("MA_DON_HANG", -1)
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }

        if (maDonHang != -1) {
            startFetching(maDonHang)
        }
    }

    private fun startFetching(id: Int) {
        val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
        val token = "Bearer ${pref.getString("TOKEN", "")}"

        RetrofitClient.instance.getProfile(token).enqueue(object : Callback<LaravelResponse<UserData>> {
            override fun onResponse(call: Call<LaravelResponse<UserData>>, response: Response<LaravelResponse<UserData>>) {
                val userName = response.body()?.data?.HoTen ?: "Khách hàng"

                // BƯỚC 2: Sau khi có tên, lấy tiếp chi tiết đơn hàng
                fetchOrderDetail(id, token, userName)
            }
            override fun onFailure(call: Call<LaravelResponse<UserData>>, t: Throwable) {
                fetchOrderDetail(id, token, "Khách hàng")
            }
        })
    }

    private fun fetchOrderDetail(id: Int, token: String, hoTen: String) {
        RetrofitClient.instance.getOrderDetail(id, token).enqueue(object : Callback<LaravelResponse<Order>> {
            override fun onResponse(call: Call<LaravelResponse<Order>>, response: Response<LaravelResponse<Order>>) {
                if (response.isSuccessful) {
                    android.util.Log.d("DEBUG_APP", "DỮ LIỆU ĐÃ VỀ: " + response.body()?.data?.MaDonHang)
                    response.body()?.data?.let { displayData(it, hoTen) }
                } else {
                    android.util.Log.e("DEBUG_APP", "LỖI SERVER: " + response.code())
                }
            }
            override fun onFailure(call: Call<LaravelResponse<Order>>, t: Throwable) {
                android.util.Log.e("DEBUG_APP", "LỖI KẾT NỐI: " + t.message)
            }
        })
    }

    private fun displayData(order: Order, hoTenUser: String) {
        // 1. Hiện mã đơn và ngày đặt
        findViewById<TextView>(R.id.tv_order_id).text = "Đơn hàng: #${order.MaDonHang}"
        findViewById<TextView>(R.id.tv_order_date).text = "Ngày đặt: ${order.NgayDatHang}"

        // 2. Hiện thông tin sản phẩm - FIX: Đổi chi_tiet thành chiTiet
        order.chiTiet?.let { list ->
            if (list.isNotEmpty()) {
                val detail = list[0]
                // FIX: Đổi bien_the -> bienThe và san_pham -> sanPham
                val tenSP = detail.bienThe?.sanPham?.TenSP ?: "Sản phẩm #${detail.MaBTSP}"

                findViewById<TextView>(R.id.tv_product_name).text = tenSP
                findViewById<TextView>(R.id.tv_product_qty).text = "Số lượng: ${detail.SLMua}"
                val imgProduct = findViewById<ImageView>(R.id.img_product) // Kiểm tra ID ImageView trong XML của bạn

                // Lấy đường dẫn ảnh từ Product hoặc BienThe
                val rawUrl = detail.bienThe?.sanPham?.hinhAnh?.DuongDanAnh ?: ""

                // Kiểm tra và nối IP server nếu cần thiết
                val fullUrl = if (rawUrl.startsWith("http")) rawUrl
                else "http://10.0.2.2:8000/$rawUrl"

                com.bumptech.glide.Glide.with(this)
                    .load(fullUrl)
                    .placeholder(R.drawable.logo_s) // Ảnh mặc định chữ S
                    .error(R.drawable.logo_s)
                    .into(imgProduct)
            }
        }

        // 3. Hiện tiền (order.TongTienDatHang đã đúng với Model)
        val totalStr = String.format("%,.0fđ", order.TongTienDatHang)
        findViewById<TextView>(R.id.tv_total_price).text = totalStr
        findViewById<TextView>(R.id.tv_final_total).text = totalStr

        // 4. Thông tin nhận hàng
        findViewById<TextView>(R.id.tv_cus_name).text = "Họ và tên: $hoTenUser"
        findViewById<TextView>(R.id.tv_cus_phone).text = "Số điện thoại: ${order.MaNguoiDung}"
        findViewById<TextView>(R.id.tv_cus_address).text = "Địa chỉ: ${order.DiaChiDatHang}"
        // 5. HIỂN THỊ TRẠNG THÁI ĐƠN HÀNG
        val tvStatus = findViewById<TextView>(R.id.tv_order_status)

        when (order.TrangThai) {
            0 -> {
                tvStatus.text = "Đang xử lý "
                tvStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            }
            1 -> {
                tvStatus.text = "Đang chuẩn bị hàng"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            }
            2 -> {
                tvStatus.text = "Đang giao"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            }
            3 -> {
                tvStatus.text = "Đã giao"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            }
            -1 -> {
                tvStatus.text = "Đã huỷ"
                tvStatus.setTextColor(android.graphics.Color.RED)
            }
            else -> {
                tvStatus.text = "Không xác định"
                tvStatus.setTextColor(android.graphics.Color.RED)
            }
        }
    }
}