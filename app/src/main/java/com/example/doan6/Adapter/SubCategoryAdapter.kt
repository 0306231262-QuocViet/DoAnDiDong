package com.example.doan6.Adapter


import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.doan6.Models.SubCategory
import com.example.doan6.R
import com.example.doan6.Views.DanhSachSanPham

//import com.example.doan6.Views.ProductActivity // Màn hình hiển thị sản phẩm

class SubCategoryAdapter(private var list: MutableList<SubCategory>) :
    RecyclerView.Adapter<SubCategoryAdapter.ViewHolder>() {

    // Lớp giữ các thành phần giao diện của mỗi item
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgIcon: ImageView = view.findViewById(R.id.imgSubIcon)
        val txtName: TextView = view.findViewById(R.id.txtSubName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sub_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.txtName.text = item.TenThuongHieu

        // Xử lý URL ảnh (Thêm IP nếu link trong DB là link tương đối)
        val rawUrl = item.LogoThuongHieu ?: ""
        val imgUrl = if (rawUrl.startsWith("http")) {
            rawUrl // Nếu là link tuyệt đối (Apple/Samsung) thì dùng luôn
        } else {
            "http://10.0.2.2:8000/$rawUrl" // Nếu là link tương đối thì mới nối IP
        }

        Glide.with(holder.itemView.context)
            .load(imgUrl)
            .placeholder(R.drawable.logo_s) // Logo mặc định của bạn
            .error(R.drawable.logo_s)
            .into(holder.imgIcon)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DanhSachSanPham::class.java)
            intent.putExtra("BRAND_ID", item.MaThuongHieu) // Truyền số 1 hoặc 2
            intent.putExtra("FILTER_NAME", item.TenThuongHieu)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = list.size

    // Hàm cập nhật danh sách khi nhấn menu trái
    fun updateList(newList: List<SubCategory>) {
        this.list.clear()
        this.list.addAll(newList)
        notifyDataSetChanged()
    }
}