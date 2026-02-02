package com.example.doan6.Views

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.MainMenuAdapter
import com.example.doan6.Adapter.SubCategoryAdapter
import com.example.doan6.R
import com.example.doan6.ViewModels.CategoryViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class DanhMuc : AppCompatActivity() {
    private val viewModel: CategoryViewModel by viewModels()
    private lateinit var mainAdapter: MainMenuAdapter
    private lateinit var subAdapter: SubCategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_danh_muc)

        setupSystemInsets()
        setupRecyclerViews()
        setupBottomNav()
        setupObservers()

        // KHỞI CHẠY: Gọi API lấy dữ liệu thực tế
        viewModel.fetchData()
    }

    private fun setupSystemInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.searchBar).setOnClickListener {
            startActivity(Intent(this, TimKiem::class.java))
        }
    }

    private fun setupRecyclerViews() {
        val rvMain = findViewById<RecyclerView>(R.id.rvMainMenu)
        val rvSub = findViewById<RecyclerView>(R.id.rvSubCategory)

        rvMain.layoutManager = LinearLayoutManager(this)

        // Khởi tạo SubAdapter trống trước
        subAdapter = SubCategoryAdapter(mutableListOf())
        rvSub.layoutManager = GridLayoutManager(this, 3)
        rvSub.adapter = subAdapter
    }

    private fun setupObservers() {
        val rvMain = findViewById<RecyclerView>(R.id.rvMainMenu)

        // Quan sát danh mục bên trái (Điện thoại, Laptop...)
        viewModel.mainCategories.observe(this) { list ->
            mainAdapter = MainMenuAdapter(list) { category ->
                viewModel.selectCategory(category)
            }
            rvMain.adapter = mainAdapter
        }

        // Quan sát thương hiệu bên phải (Apple, Samsung...)
        viewModel.selectedSubCategories.observe(this) { list ->
            subAdapter.updateList(list)
        }
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // BẮT BUỘC: Highlight đúng icon Danh mục
        bottomNav.selectedItemId = R.id.itDanhMuc

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.itTrangChu -> {
                    startActivity(Intent(this, TrangChu::class.java))
                    finish()
                    true
                }
                R.id.itDanhMuc -> true
                R.id.itGioHang -> {
                    val pref = getSharedPreferences("APP_DATA", MODE_PRIVATE)
                    val token = pref.getString("TOKEN", "")
                    if (token.isNullOrEmpty()) {
                        showLoginRequiredDialog() // Cần thêm hàm này bên dưới
                        false
                    } else {
                        startActivity(Intent(this, GioHang::class.java))
                        true
                    }
                }
                R.id.itTaiKhoan -> {
                    // SỬA: Chuyển sang ManHinhCaNhan
                    startActivity(Intent(this, ManHinhCaNhan::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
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
}