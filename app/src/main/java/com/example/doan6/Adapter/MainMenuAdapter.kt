package com.example.doan6.Adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Models.MainCategory
import com.example.doan6.R

class MainMenuAdapter(
    private val list: List<MainCategory>,
    private val onItemClick: (MainCategory) -> Unit
) : RecyclerView.Adapter<MainMenuAdapter.ViewHolder>() {

    private var selectedPosition = 0

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtMenuName)
        val layout: LinearLayout = view.findViewById(R.id.layoutItemMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_main_menu, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.txtName.text = item.TenDanhMuc

        // Logic đổi màu khi chọn
        if (selectedPosition == position) {
            holder.layout.setBackgroundColor(Color.WHITE)
            holder.txtName.setTextColor(Color.RED)
        } else {
            holder.layout.setBackgroundColor(Color.parseColor("#F5F5F5"))
            holder.txtName.setTextColor(Color.BLACK)
        }

        holder.itemView.setOnClickListener {
            val oldPos = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(oldPos)
            notifyItemChanged(selectedPosition)
            onItemClick(item)
        }
    }

    override fun getItemCount() = list.size
}