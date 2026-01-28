package com.example.movieapp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.Domain.Movies.Backdrop
import com.example.movieapp.Domain.Movies.Poster
import com.example.movieapp.R
import com.example.movieapp.Utils.ApiUtils

/**
 * Adapter cho danh sách hình ảnh (backdrop, poster)
 * Hiển thị hình ảnh của phim trong RecyclerView ngang
 * 
 * @param images Danh sách hình ảnh (Backdrop, Poster hoặc String URL)
 * @param context Context của Activity/Fragment
 */
class ImageListAdapter(
    private val images: List<Any>,
    private val context: Context
) : RecyclerView.Adapter<ImageListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = com.example.movieapp.databinding.ViewholderDetailImagesBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (val image = images[position]) {
            is Backdrop -> {
                Glide.with(holder.itemView.context)
                    .load(ApiUtils.getBackdropUrl(image.file_path))
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.binding.imgItem)
                // Click để xem ảnh fullscreen
                holder.binding.root.setOnClickListener {
                    val url = ApiUtils.getBackdropUrl(image.file_path)
                    val intent = android.content.Intent(holder.itemView.context, com.example.movieapp.Activity.ImageViewerActivity::class.java)
                    intent.putExtra("image_url", url)
                    holder.itemView.context.startActivity(intent)
                }
            }
            is Poster -> {
                Glide.with(holder.itemView.context)
                    .load(ApiUtils.getImageUrl(image.file_path))
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.binding.imgItem)
                holder.binding.root.setOnClickListener {
                    val url = ApiUtils.getImageUrl(image.file_path)
                    val intent = android.content.Intent(holder.itemView.context, com.example.movieapp.Activity.ImageViewerActivity::class.java)
                    intent.putExtra("image_url", url)
                    holder.itemView.context.startActivity(intent)
                }
            }
            is String -> {
                Glide.with(holder.itemView.context)
                    .load(image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.binding.imgItem)
                holder.binding.root.setOnClickListener {
                    val intent = android.content.Intent(holder.itemView.context, com.example.movieapp.Activity.ImageViewerActivity::class.java)
                    intent.putExtra("image_url", image)
                    holder.itemView.context.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return images.size
    }

    /**
     * ViewHolder cho item hình ảnh trong RecyclerView
     */
    class ViewHolder(val binding: com.example.movieapp.databinding.ViewholderDetailImagesBinding) : RecyclerView.ViewHolder(binding.root)
}