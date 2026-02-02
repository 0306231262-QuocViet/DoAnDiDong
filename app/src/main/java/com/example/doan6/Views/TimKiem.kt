package com.example.doan6.Views

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.SearchProductAdapter
import com.example.doan6.R
import com.example.doan6.ViewModels.TimKiemViewModel

class TimKiem : AppCompatActivity() {
// 1. Khởi tạo ViewModel
    private val viewModel: TimKiemViewModel by viewModels()
// 2. Chốt sử dụng một tên biến duy nhất là searchAdapter để tránh lỗi

    private lateinit var searchAdapter: SearchProductAdapter

    private val searchHandler = Handler(Looper.getMainLooper())

    private var searchRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tim_kiem)
// Ánh xạ các View từ XML
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val edtSearchInput = findViewById<EditText>(R.id.edtSearchInput)
        val rvSearchSuggestions = findViewById<RecyclerView>(R.id.rvSearchSuggestions)
// 3. Thiết lập RecyclerView dạng danh sách dọc (Sản phẩm gợi ý)
        rvSearchSuggestions.layoutManager = LinearLayoutManager(this)
// Khởi tạo Adapter với danh sách MutableList rỗng
        searchAdapter = SearchProductAdapter(mutableListOf())
        rvSearchSuggestions.adapter = searchAdapter
// 4. Lắng nghe kết quả tìm kiếm từ ViewModel
        viewModel.products.observe(this) { list ->
// Ghi log để kiểm tra dữ liệu trong Logcat
            Log.d("SEARCH_DEBUG", "Số lượng sản phẩm tìm thấy: ${list.size}")
            if (list.isNotEmpty()) {
// Cập nhật dữ liệu vào Adapter (Sử dụng đúng tên biến searchAdapter)
                searchAdapter.updateData(list)
            } else {
                Log.d("SEARCH_DEBUG", "Không tìm thấy sản phẩm nào")
                searchAdapter.updateData(emptyList())
            }
        }
// 5. Xử lý tìm kiếm ngay khi đang gõ (Search as you type)
        edtSearchInput.addTextChangedListener { text ->
            val query = text.toString().trim()
            searchRunnable = Runnable {
                if (query.isNotEmpty()) {
                    Log.d("SEARCH_DEBUG", "Đang gọi API tìm kiếm: $query")
                    viewModel.search(query)
                } else {
                    searchAdapter.updateData(emptyList())
                }
            }
            searchHandler.postDelayed(searchRunnable!!, 500)
        }
// Nút quay lại
        btnBack.setOnClickListener { finish() }
    }
    override fun onDestroy() {
        super.onDestroy()
        searchRunnable?.let { searchHandler.removeCallbacks(it) }
    }
}