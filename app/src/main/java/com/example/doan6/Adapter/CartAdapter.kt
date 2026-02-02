package com.example.doan6.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Models.CartModel
import com.example.doan6.R
import java.text.DecimalFormat

class CartAdapter(
    private var cartList: MutableList<CartModel>,
    private val onCartChangeListener: OnCartChangeListener
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    interface OnCartChangeListener {
        fun onTotalChange()
        fun onDeleteItem(position: Int)
    }

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbSelect: CheckBox = itemView.findViewById(R.id.cbItemSelect)
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val tvOriginalPrice: TextView = itemView.findViewById(R.id.tvOriginalPrice)
        val imgProduct: ImageView = itemView.findViewById(R.id.imgProduct)
        val btnMinus: TextView = itemView.findViewById(R.id.btnMinus)
        val btnPlus: TextView = itemView.findViewById(R.id.btnPlus)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart_product, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartList[position]
        val formatter = DecimalFormat("#,###đ")

        holder.tvName.text = item.name
        holder.tvPrice.text = formatter.format(item.price)
        holder.tvOriginalPrice.text = formatter.format(item.originalPrice)
        holder.tvQuantity.text = item.quantity.toString()
        holder.cbSelect.isChecked = item.isSelected

        // SỬA TẠI ĐÂY: Dùng Glide để load ảnh từ URL thay vì setImageResource
        com.bumptech.glide.Glide.with(holder.itemView.context)
            .load(item.imageUrl) // Sử dụng imageUrl thay cho imageRes
            .placeholder(R.drawable.avatar01) // Ảnh hiện trong lúc đang tải
            .error(R.drawable.avatar01)       // Ảnh hiện nếu bị lỗi link
            .into(holder.imgProduct)

        // Gạch ngang giá gốc
        holder.tvOriginalPrice.paintFlags = holder.tvOriginalPrice.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
        holder.cbSelect.setOnCheckedChangeListener { _, isChecked ->
            item.isSelected = isChecked
            onCartChangeListener.onTotalChange()
        }

        holder.btnPlus.setOnClickListener {
            item.quantity++
            holder.tvQuantity.text = item.quantity.toString()
            onCartChangeListener.onTotalChange()
        }

        holder.btnMinus.setOnClickListener {
            if (item.quantity > 1) {
                item.quantity--
                holder.tvQuantity.text = item.quantity.toString()
                onCartChangeListener.onTotalChange()
            }
        }

        holder.btnDelete.setOnClickListener {
            onCartChangeListener.onDeleteItem(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = cartList.size
}