package com.example.doan6.Adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.R

class VariantAdapter(
    private val list: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<VariantAdapter.ViewHolder>() {

    // Biến để theo dõi mục nào đang được chọn (mặc định là mục đầu tiên)
    private var selectedPosition = 0

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvValue: TextView = v.findViewById(R.id.tvVariantValue)
        val layout: LinearLayout = v.findViewById(R.id.layoutVariant) // Lấy layout để đổi background
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_bien_the, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val value = list[position]
        holder.tvValue.text = value

        // --- LOGIC ĐỔI MÀU ---
        if (selectedPosition == position) {
            // Khi được chọn: Viền đỏ, Chữ đỏ
            holder.layout.setBackgroundResource(R.drawable.bg_variant_selected)
            holder.tvValue.setTextColor(Color.parseColor("#EB1414"))
        } else {
            // Khi không chọn: Viền xám, Chữ đen
            holder.layout.setBackgroundResource(R.drawable.bg_variant_unselected)
            holder.tvValue.setTextColor(Color.BLACK)
        }

        holder.itemView.setOnClickListener {
            // Lưu vị trí cũ để làm mới giao diện
            val lastPosition = selectedPosition
            selectedPosition = holder.adapterPosition

            // Chỉ cập nhật lại 2 mục cần thiết để mượt mà hơn
            notifyItemChanged(lastPosition)
            notifyItemChanged(selectedPosition)

            // Trả về giá trị cho SanPham.kt
            onItemClick(value)
        }
    }

    override fun getItemCount(): Int = list.size
}