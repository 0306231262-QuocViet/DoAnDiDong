package com.example.doan6.Views

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.CheckoutAdapter
import com.example.doan6.Models.*
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import com.example.doan6.Utils.CartManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.DecimalFormat

class ThanhToan : AppCompatActivity() {
    private lateinit var rvProducts: RecyclerView
    private lateinit var tvHoTen: TextView
    private lateinit var tvSdt: TextView
    private lateinit var edtDiaChi: EditText
    private lateinit var tvTongTien: TextView
    private lateinit var btnThanhToan: Button

    private var selectedItems = mutableListOf<CartModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_thanh_toan)
        initViews()
        loadData()
        setupListeners()
    }
    private fun initViews() {
        // Ánh xạ View theo đúng ID trong XML mới nhất
        rvProducts = findViewById(R.id.rvSanPhamThanhToan)
        tvHoTen = findViewById(R.id.tvHoTenCheck)
        tvSdt = findViewById(R.id.tvSdtCheck)
        edtDiaChi = findViewById(R.id.edtDiaChi)
        tvTongTien = findViewById(R.id.tvTongTien)
        btnThanhToan = findViewById(R.id.btnThanhToan)

        // Thiết lập Toolbar quay lại
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbarCheckout)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
            rvProducts.layoutManager = LinearLayoutManager(this)
    }

    private fun loadData() {
        // 1. Lấy thông tin User từ bộ nhớ
        val pref = getSharedPreferences("APP_DATA", Context.MODE_PRIVATE)
        tvHoTen.text = "Họ tên: ${pref.getString("USER_NAME", "Chưa cập nhật")}"
        tvSdt.text = "SĐT: ${pref.getString("USER_PHONE", "Chưa cập nhật")}"

        // 2. Xử lý logic Mua ngay vs Giỏ hàng
        val buyNowItem = intent.getSerializableExtra("BUY_NOW_ITEM") as? CartModel

        if (buyNowItem != null) {
            // TRƯỜNG HỢP MUA NGAY: Chỉ hiện đúng 1 món này
            selectedItems = mutableListOf(buyNowItem)
        } else {
            // TRƯỜNG HỢP VÀO TỪ GIỎ HÀNG: Lấy các món đã tích chọn
            selectedItems = CartManager.getCart(this).filter { it.isSelected }.toMutableList()
        }

        // Hiển thị lên RecyclerView
        rvProducts.adapter = CheckoutAdapter(selectedItems)

        // Tính tổng tiền
        val totalAmount = selectedItems.sumOf { it.price * it.quantity }
        tvTongTien.text = DecimalFormat("#,### đ").format(totalAmount)
    }

    private fun setupListeners() {
        // 6. Xử lý sự kiện nhấn nút ĐẶT HÀNG
        btnThanhToan.setOnClickListener {
            val address = edtDiaChi.text.toString().trim()

            if (address.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập địa chỉ nhận hàng!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performOrderSubmission(address)
        }
    }

    private fun performOrderSubmission(address: String) {

        val TAG = "ORDER_DEBUG"
        val pref = getSharedPreferences("APP_DATA", Context.MODE_PRIVATE)
        val token = pref.getString("TOKEN", "") ?: ""

        // 2. Kiểm tra danh sách sản phẩm (Tránh crash nếu list rỗng)
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "Không có sản phẩm nào để thanh toán!", Toast.LENGTH_SHORT).show()
            return
        }

        // 3. Đảm bảo OrderRequest khớp 100% với PascalCase của Laravel
        try {
            val orderRequest = OrderRequest(
                DiaChiDatHang = address,
                PhuongThucTT = 1,
                ChiTiet = selectedItems.map {
                    OrderDetailRequest(MaBTSP = it.id.toInt(), SLMua = it.quantity)
                }
            )

            Log.d(TAG, "Dữ liệu gửi: ${com.google.gson.Gson().toJson(orderRequest)}")

            RetrofitClient.instance.createOrder("Bearer $token", orderRequest)
                .enqueue(object : Callback<OrderResponse> {
                    override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@ThanhToan, "Đặt hàng thành công!", Toast.LENGTH_LONG).show()
                            CartManager.removeSelectedItems(this@ThanhToan)
                            val intent = Intent(this@ThanhToan, TrangChu::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                            startActivity(intent)
                            finish()
                        } else {
                            val errorStr = response.errorBody()?.string() // Lưu ý: chỉ đọc được 1 lần
                            Log.e(TAG, "Lỗi Server: $errorStr")
                            Toast.makeText(this@ThanhToan, "Lỗi: $errorStr", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                        Log.e(TAG, "Lỗi kết nối: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi tạo dữ liệu: ${e.message}")
            e.printStackTrace()
        }
    }
}


