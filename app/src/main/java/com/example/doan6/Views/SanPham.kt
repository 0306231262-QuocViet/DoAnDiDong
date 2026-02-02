package com.example.doan6.Views

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.ProductImageAdapter
import com.example.doan6.Adapter.VariantAdapter
import com.example.doan6.Models.BienTheSanPham
import com.example.doan6.Models.CartModel
import com.example.doan6.Models.Product
import com.example.doan6.R
import com.example.doan6.Utils.CartManager
import com.example.doan6.ViewModels.SanPhamViewModel
import com.google.android.material.tabs.TabLayoutMediator

class SanPham : AppCompatActivity() {
    private val viewModel: SanPhamViewModel by viewModels()
    private var selectedMemory: String? = null
    private var selectedColor: String? = null
    private var currentProduct: Product? = null
    private var currentVariant: BienTheSanPham? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_san_pham)

        val productId = intent.getIntExtra("PRODUCT_ID", -1)
        if (productId != -1) viewModel.getDetail(productId) else finish()

        setupObservers()
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun setupObservers() {
        viewModel.product.observe(this) { data ->
            data?.let { product ->
                currentProduct = product
                findViewById<TextView>(R.id.tvProductName).text = product.TenSP

                // Đổi bien_the -> bienThe
                if (!product.bienThe.isNullOrEmpty()) {
                    val firstVariant = product.bienThe[0]
                    // Đổi bo_nho -> boNho và mau_sac -> mauSac
                    selectedMemory = firstVariant.boNho?.DungLuong
                    selectedColor = firstVariant.mauSac?.TenMauSac
                    updatePriceAndSelection(product)
                }

                // Đổi hinh_anh -> hinhAnh
                product.hinhAnh?.let { img ->
                    val viewPager = findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewPagerProductImages)
                    viewPager.adapter = ProductImageAdapter(listOf(img))
                    TabLayoutMediator(findViewById(R.id.tabIndicatorDetail), viewPager) { _, _ -> }.attach()
                }

                setupVariantsUI(product)
                displaySpecifications(product)
                setupActionButtons()
            }
        }
    }

    private fun setupActionButtons() {
        findViewById<ImageView>(R.id.btnAddToCart).setOnClickListener { processAddToCart() }
        findViewById<Button>(R.id.btnBuyNow).setOnClickListener { processBuyNow() }
    }

    // --- LOGIC 1: THÊM VÀO GIỎ HÀNG (LƯU VÀO LOCAL) ---
    private fun processAddToCart() {
        if (!checkLogin()) return

        if (currentVariant != null && currentProduct != null) {
            // --- BỔ SUNG KIỂM TRA SỐ LƯỢNG TẠI ĐÂY ---
            if (currentVariant!!.SLSP <= 0) {
                Toast.makeText(this, "Không đủ sản phẩm để bán", Toast.LENGTH_SHORT).show()
                return // Dừng lại, không thực hiện thêm vào giỏ
            }
            // ----------------------------------------

            val cartItem = CartModel(
                id = currentVariant!!.MaBTSP.toString(),
                name = "${currentProduct!!.TenSP} (${selectedMemory ?: ""} ${selectedColor ?: ""})",
                price = currentVariant!!.GiaSP.toLong(),
                originalPrice = currentVariant!!.GiaSP.toLong(),
                imageUrl = currentProduct!!.hinhAnh?.DuongDanAnh ?: "",
                quantity = 1,
                stock = currentVariant!!.SLSP,
                isSelected = true
            )

            CartManager.addToCart(this, cartItem)
            Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Vui lòng chọn đầy đủ phiên bản!", Toast.LENGTH_SHORT).show()
        }
    }

    // --- LOGIC 2: MUA NGAY (TRUYỀN TRỰC TIẾP, KHÔNG LƯU GIỎ HÀNG) ---
    private fun processBuyNow() {
        if (!checkLogin()) return

        if (currentVariant == null || currentProduct == null) {
            Toast.makeText(this, "Vui lòng chọn đầy đủ phiên bản!", Toast.LENGTH_SHORT).show()
            return
        }

        // --- BỔ SUNG KIỂM TRA SỐ LƯỢNG TẠI ĐÂY ---
        if (currentVariant!!.SLSP <= 0) {
            Toast.makeText(this, "Không đủ sản phẩm để bán", Toast.LENGTH_SHORT).show()
            return // Dừng lại, không cho StartActivity ThanhToan
        }
        // ----------------------------------------

        val buyNowItem = CartModel(
            id = currentVariant!!.MaBTSP.toString(),
            name = "${currentProduct!!.TenSP} (${selectedMemory ?: ""} ${selectedColor ?: ""})",
            price = currentVariant!!.GiaSP.toLong(),
            originalPrice = currentVariant!!.GiaSP.toLong(),
            imageUrl = currentProduct!!.hinhAnh?.DuongDanAnh ?: "",
            quantity = 1,
            stock = currentVariant!!.SLSP,
            isSelected = true
        )

        val intent = Intent(this, ThanhToan::class.java)
        intent.putExtra("BUY_NOW_ITEM", buyNowItem)
        startActivity(intent)
    }

    private fun updatePriceAndSelection(product: Product) {
        // Đổi bien_the -> bienThe, bo_nho -> boNho, mau_sac -> mauSac
        currentVariant = product.bienThe?.find {
            it.boNho?.DungLuong == selectedMemory && it.mauSac?.TenMauSac == selectedColor
        }

        currentVariant?.let {
            findViewById<TextView>(R.id.tvProductPrice).text = String.format("%,.0f đ", it.GiaSP)
            findViewById<TextView>(R.id.tvProductQuantity).text = "Còn lại: ${it.SLSP}"
        }
    }

    private fun setupVariantsUI(product: Product) {
        // Cập nhật bienThe, boNho, mauSac
        if (!product.bienThe.isNullOrEmpty()) {
            val listDungLuong = product.bienThe.mapNotNull { bt -> bt.boNho?.DungLuong }.distinct()
            setupVariantRecyclerView(R.id.rvMemoryVariants, listDungLuong) { memory ->
                selectedMemory = memory
                updatePriceAndSelection(product)
            }

            val listMauSac = product.bienThe.mapNotNull { bt -> bt.mauSac?.TenMauSac }.distinct()
            setupVariantRecyclerView(R.id.rvColorVariants, listMauSac) { color ->
                selectedColor = color
                updatePriceAndSelection(product)
            }
        }
    }

    private fun displaySpecifications(it: Product) {
        // Cập nhật các trường kỹ thuật theo camelCase mới
        findViewById<TextView>(R.id.tvChipset).text = "Chipset: ${it.chipset?.TenChipset ?: "N/A"}"
        findViewById<TextView>(R.id.tvCPU).text = "Loại CPU: ${it.loaiCPU?.TenLoaiCPU ?: "N/A"}"
        findViewById<TextView>(R.id.tvScreenSize).text = "Kích thước: ${it.kichThuocMH?.TenKichThuoc ?: "N/A"}"
        findViewById<TextView>(R.id.tvScreenTech).text = "Công nghệ MH: ${it.congNgheMH?.TenCongNghe ?: "N/A"}"
        findViewById<TextView>(R.id.tvResolution).text = "Độ phân giải: ${it.doPhanGiaiMH?.TenDoPhanGiai ?: "N/A"}"
        findViewById<TextView>(R.id.tvScreenFeature).text = "Tính năng MH: ${it.tinhNangMH ?.TenTinhNang?: "N/A"}"
        findViewById<TextView>(R.id.tvAccessoryType).text = "Loại phụ kiện: ${it.loaiPhuKien?.TenLoaiPhuKien ?: "N/A"}"
    }

    private fun setupVariantRecyclerView(recyclerViewId: Int, data: List<String>, onSelected: (String) -> Unit) {
        val recyclerView = findViewById<RecyclerView>(recyclerViewId)
        recyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = VariantAdapter(data) { onSelected(it) }
    }
    private fun checkLogin(): Boolean {
        val pref = getSharedPreferences("APP_DATA", Context.MODE_PRIVATE)
        val token = pref.getString("TOKEN", "")

        if (token.isNullOrEmpty()) {
            showLoginRequiredDialog() // Đảm bảo bạn cũng có hàm hiển thị Dialog này
            return false
        }
        return true
    }
    private fun showLoginRequiredDialog() {
        val view = layoutInflater.inflate(R.layout.layout_dialog_cells, null)
        val dialog = AlertDialog.Builder(this).setView(view).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Ánh xạ các nút trong layout_dialog_cells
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