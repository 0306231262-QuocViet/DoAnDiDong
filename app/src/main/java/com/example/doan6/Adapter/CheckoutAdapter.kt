package com.example.doan6.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.doan6.Models.CartModel
import com.example.doan6.R
import java.text.DecimalFormat

class CheckoutAdapter(private val items: List<CartModel>) :
    RecyclerView.Adapter<CheckoutAdapter.CheckoutViewHolder>() {

    class CheckoutViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.imgProduct)
        val tvName: TextView = view.findViewById(R.id.tvProductName)
        val tvVariant: TextView = view.findViewById(R.id.tvVariantValue)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvQuantity: TextView = view.findViewById(R.id.tvQuantity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckoutViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_checkout, parent, false)
        return CheckoutViewHolder(view)
    }

    override fun onBindViewHolder(holder: CheckoutViewHolder, position: Int) {
        val item = items[position]
        val formatter = DecimalFormat("#,### đ")

        holder.tvName.text = item.name
        holder.tvPrice.text = formatter.format(item.price)
        holder.tvQuantity.text = "x${item.quantity}"

        // Load ảnh từ URL bằng Glide
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .placeholder(R.drawable.avatar01)
            .into(holder.imgProduct)
    }

    override fun getItemCount() = items.size
}