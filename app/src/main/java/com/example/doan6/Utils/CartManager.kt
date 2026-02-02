package com.example.doan6.Utils

import android.content.Context
import com.example.doan6.Models.CartModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object CartManager {
    private const val PREF_NAME = "MyCartPrefs"
    private const val KEY_CART = "cart_list"
    private val gson = Gson()

    // 1. Lấy danh sách giỏ hàng từ máy
    fun getCart(context: Context): MutableList<CartModel> {
        val sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val jsonString = sharedPreferences.getString(KEY_CART, null)

        return if (jsonString != null) {
            val type = object : TypeToken<MutableList<CartModel>>() {}.type
            gson.fromJson(jsonString, type)
        } else {
            mutableListOf()
        }
    }

    // 2. Lưu danh sách xuống bộ nhớ
    fun saveCart(context: Context, cartList: MutableList<CartModel>) {
        val sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        val jsonString = gson.toJson(cartList)
        editor.putString(KEY_CART, jsonString)
        editor.apply()
    }

    // 3. THÊM MỚI: Xóa các món đã mua thành công (Fix lỗi image_98c824)
    fun removeSelectedItems(context: Context) {
        val currentCart = getCart(context).toMutableList()

        // Lọc bỏ món đã chọn và phải dùng .toMutableList() để sửa lỗi mismatch
        val updatedCart = currentCart.filter { !it.isSelected }.toMutableList()

        saveCart(context, updatedCart)
    }

    // 4. Thêm sản phẩm vào giỏ
    fun addToCart(context: Context, product: CartModel) {
        val currentCart = getCart(context)
        val existingItem = currentCart.find { it.id == product.id }

        if (existingItem != null) {
            existingItem.quantity += product.quantity
        } else {
            currentCart.add(product)
        }
        saveCart(context, currentCart)
    }

    // 5. Xóa sạch giỏ hàng (Khi đăng xuất)
    fun clearCart(context: Context) {
        val sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sharedPreferences.edit().remove(KEY_CART).apply()
    }
}