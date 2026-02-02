package com.example.doan6.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.R

class BienTheAdapter(
    private val items: List<String>,
    private val onItemClick: (String, Int) -> Unit
) : RecyclerView.Adapter<BienTheAdapter.ViewHolder>() {

    private var selectedPosition = 0 // Mặc định chọn vị trí đầu tiên

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvValue: TextView = view.findViewById(R.id.tvVariantValue)
        val layout: LinearLayout = view.findViewById(R.id.layoutVariant)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_bien_the, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvValue.text = items[position]

        // Xử lý đổi màu khi được chọn
        if (selectedPosition == position) {
            holder.layout.setBackgroundResource(R.drawable.bg_border_red) // Viền đỏ
            holder.tvValue.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.red_cellphones))
        } else {
            holder.layout.setBackgroundResource(R.drawable.bg_border_grey) // Viền xám
            holder.tvValue.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.black))
        }

        holder.itemView.setOnClickListener {
            val oldPos = selectedPosition
            selectedPosition = holder.bindingAdapterPosition
            notifyItemChanged(oldPos)
            notifyItemChanged(selectedPosition)
            onItemClick(items[position], selectedPosition)
        }
    }

    override fun getItemCount() = items.size
}