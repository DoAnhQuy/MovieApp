package com.example.movieapp.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.Domain.Genres.Genre
import com.example.movieapp.R

// Adapter để hiển thị danh sách các thể loại phim trong RecyclerView
class CategoryAdapter(
    private val categories: List<Genre>, // Danh sách các đối tượng Genre
    private val onCategoryClick: (Genre) -> Unit // Lambda function được gọi khi một thể loại được click
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    // ViewHolder để giữ các view cho mỗi item thể loại (dùng ViewBinding)
    inner class CategoryViewHolder(val binding: com.example.movieapp.databinding.ViewholderGenreBinding) : RecyclerView.ViewHolder(binding.root)

    // Tạo ViewHolder mới (được gọi bởi layout manager)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = com.example.movieapp.databinding.ViewholderGenreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    // Gán dữ liệu vào ViewHolder tại vị trí được chỉ định
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position] // Lấy đối tượng Category tại vị trí hiện tại
        holder.binding.genreTitle.text = category.name // Gán tên thể loại vào TextView
        // Thiết lập lắng nghe sự kiện click cho item
        holder.binding.root.setOnClickListener { onCategoryClick(category) }
    }

    // Trả về tổng số lượng item trong danh sách
    override fun getItemCount() = categories.size
}
