package com.example.doan6.Adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.doan6.Models.Product
import com.example.doan6.R
import com.example.doan6.Views.SanPham

class ProductAdapter(private var productList: MutableList<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTenSP: TextView = itemView.findViewById(R.id.tvProductName)
        val txtGiaSP: TextView = itemView.findViewById(R.id.tvProductPrice)
        val imgProduct: ImageView = itemView.findViewById(R.id.imgProduct)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.txtTenSP.text = product.TenSP

        // FIX: Đổi bien_the -> bienThe
        val giaHienThi = if (product.GiaTien > 0) product.GiaTien
        else if (!product.bienThe.isNullOrEmpty()) product.bienThe!![0].GiaSP
        else 0.0
        holder.txtGiaSP.text = String.format("%,.0f đ", giaHienThi)

        // FIX: Đổi hinh_anh -> hinhAnh
        if (product.hinhAnh != null) {
            val rawUrl = product.hinhAnh.DuongDanAnh
            val fullUrl = if (rawUrl.startsWith("http")) rawUrl
            else "http://10.0.2.2:8000/$rawUrl"

            Glide.with(holder.itemView.context)
                .load(fullUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.image_error)
                .into(holder.imgProduct)
        } else {
            holder.imgProduct.setImageResource(R.drawable.no_image)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, SanPham::class.java)
            intent.putExtra("PRODUCT_ID", product.MaSP)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = productList.size

    // Hàm cập nhật danh sách khi tìm kiếm hoặc tải trang chủ
    fun updateList(newList: List<Product>) {
        productList.clear()
        productList.addAll(newList)
        notifyDataSetChanged()
    }
}