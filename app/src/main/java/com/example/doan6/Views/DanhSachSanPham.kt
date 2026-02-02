package com.example.doan6.Views

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.ProductAdapter
import com.example.doan6.Models.Product
import com.example.doan6.Network.RetrofitClient
import com.example.doan6.Network.LaravelResponse
import com.example.doan6.Network.PaginatedResponse
import com.example.doan6.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DanhSachSanPham : AppCompatActivity() {

    private lateinit var productAdapter: ProductAdapter
    private var productList: MutableList<Product> = mutableListOf()
    private var brandId: Int = -1

    // THÊM: Biến quản lý phân trang
    private var currentPage = 1
    private var lastPage = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_danh_sach_san_pham)

        // 1. Nhận ID thương hiệu từ Intent
        brandId = intent.getIntExtra("BRAND_ID", -1)
        val filterName = intent.getStringExtra("FILTER_NAME") ?: "Sản phẩm"

        // 2. Thiết lập UI
        findViewById<TextView>(R.id.txtTitle).text = "Danh sách $filterName"
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val rvList = findViewById<RecyclerView>(R.id.rvProductList)
        rvList.layoutManager = GridLayoutManager(this, 2)

        productAdapter = ProductAdapter(productList)
        rvList.adapter = productAdapter

        // THÊM: Xử lý sự kiện nút phân trang
        val btnPrev = findViewById<Button>(R.id.btnPrev)
        val btnNext = findViewById<Button>(R.id.btnNext)

        btnPrev.setOnClickListener {
            if (currentPage > 1) {
                currentPage--
                fetchProductsFromApi()
            }
        }

        btnNext.setOnClickListener {
            if (currentPage < lastPage) {
                currentPage++
                fetchProductsFromApi()
            }
        }

        // 3. Gọi API lần đầu
        fetchProductsFromApi()
    }

    private fun fetchProductsFromApi() {
        // SỬA: Sử dụng biến currentPage thay vì số 1 cố định
        val call = if (brandId != -1) {
            RetrofitClient.instance.getProductsByBrand(brandId = brandId, page = currentPage)
        } else {
            RetrofitClient.instance.getProducts(page = currentPage)
        }

        call.enqueue(object : Callback<LaravelResponse<PaginatedResponse<Product>>> {
            override fun onResponse(
                call: Call<LaravelResponse<PaginatedResponse<Product>>>,
                response: Response<LaravelResponse<PaginatedResponse<Product>>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val paginatedData = response.body()?.data // Đối tượng PaginatedResponse
                    val result = paginatedData?.data ?: emptyList()

                    // Cập nhật danh sách sản phẩm
                    productList.clear()
                    productList.addAll(result)
                    productAdapter.notifyDataSetChanged()

                    // THÊM: Cập nhật thông tin trang từ Server
                    currentPage = paginatedData?.current_page ?: 1
                    lastPage = paginatedData?.last_page ?: 1

                    updatePaginationUI()

                    // Cuộn về đầu danh sách khi chuyển trang
                    findViewById<RecyclerView>(R.id.rvProductList).scrollToPosition(0)
                }
            }

            override fun onFailure(call: Call<LaravelResponse<PaginatedResponse<Product>>>, t: Throwable) {
                Toast.makeText(this@DanhSachSanPham, "Lỗi kết nối: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // THÊM: Hàm cập nhật trạng thái các nút bấm
    private fun updatePaginationUI() {
        val btnPrev = findViewById<Button>(R.id.btnPrev)
        val btnNext = findViewById<Button>(R.id.btnNext)
        val txtIndicator = findViewById<TextView>(R.id.txtPageIndicator)

        txtIndicator.text = "Trang $currentPage / $lastPage"

        // Vô hiệu hóa nút nếu không thể chuyển trang
        btnPrev.isEnabled = currentPage > 1
        btnNext.isEnabled = currentPage < lastPage

        // Tùy chọn: Nếu chỉ có 1 trang thì ẩn luôn thanh phân trang cho đẹp
        // val layoutPagination = findViewById<LinearLayout>(R.id.layoutPagination)
        // layoutPagination.visibility = if (lastPage > 1) View.VISIBLE else View.GONE
    }
}