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

class SearchProductAdapter(private var productList: MutableList<Product>) :
    RecyclerView.Adapter<SearchProductAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvProductName)
        val price: TextView = v.findViewById(R.id.tvProductPrice)
        val img: ImageView = v.findViewById(R.id.imgProduct)
    }

    fun updateData(newList: List<Product>) {
        this.productList.clear()
        this.productList.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Sử dụng layout nằm ngang cho tìm kiếm
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_horizontal, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = productList[position]
        holder.name.text = p.TenSP

        // Hiển thị giá (Ưu tiên GiaTien > 0 từ Navicat)
        val gia = if (p.GiaTien > 0) p.GiaTien else p.bienThe?.getOrNull(0)?.GiaSP ?: 0.0
        holder.price.text = String.format("%,.0f đ", gia)

        // SỬA: Kiểm tra đối tượng hinh_anh đơn lẻ
        if (p.hinhAnh != null) {
            val rawUrl = p.hinhAnh.DuongDanAnh
            // Nối IP máy chủ để nạp được ảnh thật
            val fullUrl = if (rawUrl.startsWith("http")) rawUrl
            else "http://10.0.2.2:8000/$rawUrl"

            Glide.with(holder.itemView.context)
                .load(fullUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.image_error)
                .into(holder.img)
        } else {
            holder.img.setImageResource(R.drawable.no_image)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, SanPham::class.java)
            intent.putExtra("PRODUCT_ID", p.MaSP)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = productList.size
}