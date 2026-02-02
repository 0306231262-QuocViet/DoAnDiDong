package com.example.doan6.Adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Models.Order
import com.example.doan6.R
import com.example.doan6.Views.ChiTietDonHang

class OrderAdapter(private val orders: List<Order>) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvProductName)
        val tvDate: TextView = view.findViewById(R.id.tvOrderDate)
        val tvPrice: TextView = view.findViewById(R.id.tvOrderPrice)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orders[position]
        holder.tvName.text = "Đơn hàng #${order.MaDonHang}"
        holder.tvDate.text = order.NgayDatHang // Khớp với JSON

        // Hiện đúng số tiền 60M thay vì số 0
        holder.tvPrice.text = String.format("%,.0fđ", order.TongTienDatHang)

        holder.tvStatus.text = when(order.TrangThai) {
            0 -> "Đang xử lý"
            1 -> "Đang chuẩn bị hàng"
            2 -> "Đang giao"
            3 -> "Đã giao"
            -1 -> "Đã hủy" // Bổ sung logic hiển thị cho mã -1
            else -> "Đang cập nhật"
        }
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, ChiTietDonHang::class.java)
            intent.putExtra("MA_DON_HANG", order.MaDonHang) // Gửi mã đơn hàng đi
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = orders.size
}