package com.example.doan6.Views

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.OrderAdapter
import com.example.doan6.Models.Order
import com.example.doan6.Models.UserData
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.R
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LichSuDonHang : AppCompatActivity() {

    private lateinit var rcvOrders: RecyclerView
    private lateinit var tvTotalOrderCount: TextView
    private lateinit var tvUserName: TextView
    private lateinit var tvUserPhone: TextView
    private lateinit var tvEmpty: TextView

    // Danh sách để quản lý và đổi màu hàng loạt các nút bấm
    private lateinit var filterButtons: List<MaterialButton>
    private var allOrders = mutableListOf<Order>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lich_su_don_hang)

        // Thiết lập padding để giao diện không bị đè bởi thanh hệ thống
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        fetchData()
        setupFilterButtons()

        // Mặc định chọn nút "TẤT CẢ" (tô đỏ) khi vừa vào màn hình
        updateButtonStyles(findViewById(R.id.btnAll))
    }

    private fun initViews() {
        rcvOrders = findViewById(R.id.rcv_lsdonhang)
        tvTotalOrderCount = findViewById(R.id.tvTotalOrderCount)
        tvUserName = findViewById(R.id.tvUserNameOrder)
        tvUserPhone = findViewById(R.id.tvUserPhoneOrder)
        tvEmpty = findViewById(R.id.tv_empty)

        rcvOrders.layoutManager = LinearLayoutManager(this)
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }

        // Khởi tạo danh sách nút bấm để xử lý hiệu ứng
        filterButtons = listOf(
            findViewById(R.id.btnAll),
            findViewById(R.id.btnProcessing),
            findViewById(R.id.btnPreparing),
            findViewById(R.id.btnShipping),
            findViewById(R.id.btnDelivered),
            findViewById(R.id.btnCancelled)
        )
    }

    /**
     * Hàm xử lý đổi màu: Nút được chọn sẽ màu đỏ, các nút còn lại quay về màu trắng viền xám.
     *
     */
    private fun updateButtonStyles(selectedButton: MaterialButton) {
        filterButtons.forEach { button ->
            if (button == selectedButton) {
                // TRẠNG THÁI ĐƯỢC CHỌN: Nền đỏ, chữ trắng
                button.backgroundTintList = ColorStateList.valueOf(getColor(R.color.red_cellphones))
                button.setTextColor(getColor(R.color.white))
                button.strokeWidth = 0 // Bỏ viền khi đang chọn
            } else {
                // TRẠNG THÁI BÌNH THƯỜNG: Nền trắng/trong suốt, chữ đen, viền xám
                button.backgroundTintList = ColorStateList.valueOf(getColor(android.R.color.transparent))
                // Sửa lỗi tham chiếu màu sắc (dùng android.R.color.black thay vì R.id)
                button.setTextColor(getColor(android.R.color.black))

                // Thêm viền xám mảnh để giống mẫu CellphoneS
                button.strokeColor = ColorStateList.valueOf(getColor(android.R.color.darker_gray))
                button.strokeWidth = 2
            }
        }
    }

    private fun fetchData() {
        val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
        val token = "Bearer ${pref.getString("TOKEN", "")}"

        // 1. Lấy thông tin User (Hiện SĐT đầy đủ)
        RetrofitClient.instance.getProfile(token).enqueue(object : Callback<LaravelResponse<UserData>> {
            override fun onResponse(call: Call<LaravelResponse<UserData>>, response: Response<LaravelResponse<UserData>>) {
                if (response.isSuccessful) {
                    val user = response.body()?.data
                    user?.let {
                        tvUserName.text = it.HoTen.uppercase()
                        tvUserPhone.text = it.MaNguoiDung // Hiện SĐT đầy đủ
                    }
                }
            }
            override fun onFailure(call: Call<LaravelResponse<UserData>>, t: Throwable) {}
        })

        // 2. Lấy danh sách Đơn hàng
        RetrofitClient.instance.getOrderHistory(token).enqueue(object : Callback<LaravelResponse<List<Order>>> {
            override fun onResponse(call: Call<LaravelResponse<List<Order>>>, response: Response<LaravelResponse<List<Order>>>) {
                if (response.isSuccessful) {
                    allOrders = (response.body()?.data ?: emptyList()).toMutableList()
                    updateUI(allOrders)
                }
            }
            override fun onFailure(call: Call<LaravelResponse<List<Order>>>, t: Throwable) {
                Toast.makeText(this@LichSuDonHang, "Lỗi kết nối đơn hàng", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(list: List<Order>) {
        tvTotalOrderCount.text = list.size.toString()
        if (list.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rcvOrders.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rcvOrders.visibility = View.VISIBLE
            rcvOrders.adapter = OrderAdapter(list)
        }
    }

    private fun setupFilterButtons() {
        // Khai báo Map để liên kết ID nút với tên trạng thái
        val buttonsMap = mapOf<Int, String>(
            R.id.btnAll to "Tất cả",
            R.id.btnProcessing to "Đang xử lý",
            R.id.btnPreparing to "Đang chuẩn bị hàng",
            R.id.btnShipping to "Đang giao",
            R.id.btnDelivered to "Đã giao",
            R.id.btnCancelled to "Đã hủy"
        )

        buttonsMap.forEach { (id, statusName) ->
            val btn = findViewById<MaterialButton>(id)
            btn.setOnClickListener {
                // Khi nhấn nút: Đổi màu nút đó và reset màu các nút khác
                updateButtonStyles(btn)

                if (statusName == "Tất cả") {
                    updateUI(allOrders)
                } else {
                    val statusCode = when(statusName) {
                        "Đang xử lý" -> 0
                        "Đang chuẩn bị hàng" -> 1
                        "Đang giao" -> 2
                        "Đã giao" -> 3
                        "Đã hủy" -> -1
                        else -> -2
                    }
                    val filtered = allOrders.filter { it.TrangThai == statusCode }
                    updateUI(filtered)
                }
            }
        }
    }
}