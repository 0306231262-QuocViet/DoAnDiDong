package com.example.doan6.Views

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.doan6.Adapter.*
import com.example.doan6.Models.Product
import com.example.doan6.R
import com.example.doan6.ViewModels.TrangChuViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class TrangChu : AppCompatActivity() {
    private lateinit var viewPager: ViewPager2
    private val viewModel: TrangChuViewModel by viewModels()
    private val sliderHandler = Handler(Looper.getMainLooper())
    private var bannerSize = 0

    private lateinit var productAdapter: ProductAdapter
    private var productList = mutableListOf<Product>()

    // THÊM: Biến quản lý phân trang
    private var currentPage = 1
    private var lastPage = 1

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_trang_chu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupRecyclerView()
        setupNavigation()
        setupPagination() // THÊM: Thiết lập nút bấm phân trang
        setupObservers()
    }

    private fun setupRecyclerView() {
        val rvProducts = findViewById<RecyclerView>(R.id.rvProducts)
        rvProducts.layoutManager = GridLayoutManager(this, 2)
        productAdapter = ProductAdapter(productList)
        rvProducts.adapter = productAdapter
    }

    // THÊM: Thiết lập sự kiện cho các nút TRƯỚC/SAU
    private fun setupPagination() {
        val btnPrev = findViewById<Button>(R.id.btnPrevHome)
        val btnNext = findViewById<Button>(R.id.btnNextHome)

        btnPrev.setOnClickListener {
            if (currentPage > 1) {
                currentPage--
                viewModel.fetchProducts(currentPage) // Gọi API lấy trang trước
            }
        }

        btnNext.setOnClickListener {
            if (currentPage < lastPage) {
                currentPage++
                viewModel.fetchProducts(currentPage) // Gọi API lấy trang sau
            }
        }
    }

    private fun setupObservers() {
        viewPager = findViewById(R.id.viewPagerBanner)
        val tabLayout = findViewById<TabLayout>(R.id.tabIndicator)

        viewModel.banners.observe(this) { banners ->
            if (banners.isNotEmpty()) {
                bannerSize = banners.size
                viewPager.adapter = BannerAdapter(banners)
                TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()
                startAutoSlider()
            }
        }

        // SỬA: Quan sát dữ liệu phân trang (bao gồm list sản phẩm và số trang)
        viewModel.paginatedData.observe(this) { response ->
            // 1. Cập nhật dữ liệu hiển thị
            productList.clear()
            productList.addAll(response.data)
            productAdapter.notifyDataSetChanged()

            // 2. Cập nhật thông tin trang
            currentPage = response.current_page
            lastPage = response.last_page
            updatePaginationUI()
        }
    }

    // THÊM: Hàm cập nhật giao diện phân trang
    private fun updatePaginationUI() {
        val txtIndicator = findViewById<TextView>(R.id.txtPageIndicatorHome)
        val btnPrev = findViewById<Button>(R.id.btnPrevHome)
        val btnNext = findViewById<Button>(R.id.btnNextHome)

        txtIndicator.text = "Trang $currentPage / $lastPage"

        // Vô hiệu hóa nút nếu không thể bấm tiếp
        btnPrev.isEnabled = currentPage > 1
        btnNext.isEnabled = currentPage < lastPage
    }

    private fun setupNavigation() {
        val searchBar = findViewById<View>(R.id.searchBar)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        searchBar.setOnClickListener { startActivity(Intent(this, TimKiem::class.java)) }
        bottomNav.selectedItemId = R.id.itTrangChu
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.itTrangChu -> true
                R.id.itDanhMuc -> {
                    startActivity(Intent(this, DanhMuc::class.java))
                    true
                }
                R.id.itGioHang -> {
                    val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
                    val token = pref.getString("TOKEN", "")

                    if (token.isNullOrEmpty()) {
                        // Nếu chưa đăng nhập, hiện Dialog yêu cầu như mẫu CellphoneS
                        showLoginRequiredDialog()
                        false
                    } else {
                        // Nếu đã đăng nhập, chuyển sang màn hình Giỏ hàng
                        startActivity(Intent(this, GioHang::class.java))
                        true
                    }
                }
                R.id.itTaiKhoan -> {
                    val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
                    val token = pref.getString("TOKEN", "")

                    if (token.isNullOrEmpty()) {
                        showLoginRequiredDialog()
                        false
                    } else {
                        startActivity(Intent(this, ManHinhCaNhan::class.java))
                        true
                    }
                }
                else -> false
            }
        }
    }

    private fun showLoginRequiredDialog() {
        val view = layoutInflater.inflate(R.layout.layout_dialog_cells, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(view)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnClose = view.findViewById<ImageButton>(R.id.btnCloseDialog)
        val btnRegister = view.findViewById<Button>(R.id.btnDialogRegister)
        val btnLogin = view.findViewById<Button>(R.id.btnDialogLogin)

        btnClose.setOnClickListener { dialog.dismiss() }
        btnRegister.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, DangKy::class.java))
        }
        btnLogin.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, DangNhap::class.java))
        }
        dialog.show()
    }

    private val sliderRunnable = Runnable {
        if (bannerSize > 0) {
            viewPager.currentItem = (viewPager.currentItem + 1) % bannerSize
            startAutoSlider()
        }
    }

    private fun startAutoSlider() {
        sliderHandler.removeCallbacks(sliderRunnable)
        sliderHandler.postDelayed(sliderRunnable, 3000)
    }

    override fun onPause() { super.onPause(); sliderHandler.removeCallbacks(sliderRunnable) }
    override fun onResume() { super.onResume(); startAutoSlider() }
}