package com.example.doan6.Views

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Adapter.CartAdapter
import com.example.doan6.Models.CartModel
import com.example.doan6.R
import com.example.doan6.Utils.CartManager
import java.text.DecimalFormat

class GioHang : AppCompatActivity(), CartAdapter.OnCartChangeListener {

    private lateinit var rcvCart: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var cbSelectAll: CheckBox
    private lateinit var btnBuyNow: Button

    private lateinit var adapter: CartAdapter
    private var cartList = mutableListOf<CartModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gio_hang)

        setupToolbar()
        initViews()
        loadCartData()
        setupListeners()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.mytoolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun initViews() {
        rcvCart = findViewById(R.id.rcvCart)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        cbSelectAll = findViewById(R.id.cbSelectAll)
        btnBuyNow = findViewById(R.id.btnBuyNow)
        rcvCart.layoutManager = LinearLayoutManager(this)
    }

    private fun loadCartData() {
        cartList.clear()
        cartList.addAll(CartManager.getCart(this))
        adapter = CartAdapter(cartList, this)
        rcvCart.adapter = adapter
        calculateTotal()
    }

    private fun setupListeners() {
        cbSelectAll.setOnClickListener {
            val isChecked = cbSelectAll.isChecked
            cartList.forEach { it.isSelected = isChecked }
            adapter.notifyDataSetChanged()
            onTotalChange()
        }

        btnBuyNow.setOnClickListener {
            // 1. Lấy danh sách các sản phẩm đang được tích chọn
            val selectedItems = cartList.filter { it.isSelected }

            // 2. Kiểm tra xem có món nào được chọn chưa
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Bạn chưa chọn sản phẩm nào!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 3. KIỂM TRA SỐ LƯỢNG MUA SO VỚI TỒN KHO
            for (item in selectedItems) {
                // Giả sử stock là biến lưu SLSP bạn đã truyền vào CartModel
                if (item.quantity > item.stock) {
                    Toast.makeText(
                        this,
                        "Sản phẩm ${item.name} không đủ hàng (Còn lại: ${item.stock})",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener // Chặn không cho đi tiếp màn hình ThanhToan
                }
            }

            // 4. Nếu mọi thứ OK, chuyển sang màn hình THANH TOÁN
            val intent = Intent(this, ThanhToan::class.java)
            startActivity(intent)
        }
    }

    private fun calculateTotal() {
        var total: Long = 0
        var isAllSelected = cartList.isNotEmpty()

        for (item in cartList) {
            if (item.isSelected) {
                total += (item.price * item.quantity)
            } else {
                isAllSelected = false
            }
        }

        val formatter = DecimalFormat("#,### đ")
        tvTotalPrice.text = if (total > 0) formatter.format(total) else "0 đ"
        if (cbSelectAll.isChecked != isAllSelected) cbSelectAll.isChecked = isAllSelected
    }

    override fun onDeleteItem(position: Int) {
        if (position in cartList.indices) {
            cartList.removeAt(position)
            adapter.notifyItemRemoved(position)
            adapter.notifyItemRangeChanged(position, cartList.size)
            if (cartList.isEmpty()) cbSelectAll.isChecked = false
            onTotalChange()
        }
    }

    override fun onTotalChange() {
        calculateTotal()
        // Lưu lại trạng thái isSelected vào bộ nhớ máy
        CartManager.saveCart(this, cartList)
    }
}