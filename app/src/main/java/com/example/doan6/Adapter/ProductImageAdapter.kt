package com.example.doan6.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.doan6.Models.HinhAnh
import com.example.doan6.R

class ProductImageAdapter(private val imageList: List<HinhAnh>) :
    RecyclerView.Adapter<ProductImageAdapter.ImageViewHolder>() {

    class ImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // ĐÃ SỬA: Dùng đúng ID 'imgSlider' từ file XML của bạn
        val imageView: ImageView = view.findViewById(R.id.imgSlider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_image, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val hinhAnh = imageList[position]

        // Dùng Glide để nạp link URL từ API
        Glide.with(holder.itemView.context)
            .load(hinhAnh.DuongDanAnh)
            .placeholder(R.drawable.placeholder)
            .error(R.drawable.image_error)
            .into(holder.imageView)
    }

    override fun getItemCount(): Int = imageList.size
}