package com.example.doan6.Adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.doan6.Models.SpecItem
import com.example.doan6.R

// Thêm cặp ngoặc đơn () sau SpecViewHolder>
class  TechnicalSpecsAdapter(private val specs: List<SpecItem>) :
    RecyclerView.Adapter<TechnicalSpecsAdapter.SpecViewHolder>() {

    class SpecViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvSpecLabel)
        val tvValue: TextView = view.findViewById(R.id.tvSpecValue)
        val layout: LinearLayout = view.findViewById(R.id.layoutSpecItem)
    }

    // Thực hiện hàm onCreateViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpecViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_spec, parent, false)
        return SpecViewHolder(view)
    }

    // THÊM HÀM NÀY: Đổ dữ liệu vào view và tạo màu xen kẽ
    override fun onBindViewHolder(holder: SpecViewHolder, position: Int) {
        val spec = specs[position]
        holder.tvLabel.text = spec.label
        holder.tvValue.text = spec.value

        // Màu xen kẽ cho bảng thông số
        if (position % 2 == 0) {
            holder.layout.setBackgroundColor(Color.parseColor("#F8F8F8"))
        } else {
            holder.layout.setBackgroundColor(Color.WHITE)
        }
    }

    // THÊM HÀM NÀY: Trả về số lượng phần tử
    override fun getItemCount() = specs.size
}