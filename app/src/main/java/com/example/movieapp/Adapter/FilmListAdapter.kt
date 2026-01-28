package com.example.movieapp.Adapter

import androidx.recyclerview.widget.RecyclerView
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.example.movieapp.Activity.DetailActivity
import com.example.movieapp.R
import com.example.movieapp.Utils.ApiUtils
import android.content.SharedPreferences
import android.widget.Toast
import com.google.gson.Gson
import androidx.core.content.ContextCompat
import com.example.movieapp.databinding.ViewholderFilmBinding

/**
 * Adapter cho danh sách phim
 * Hiển thị danh sách phim trong RecyclerView
 * 
 * @param movies Danh sách phim cần hiển thị
 * @param context Context của Activity/Fragment
 */
class FilmListAdapter(
    private val movies: List<com.example.movieapp.Domain.Common.MovieResult>,
    private val context: Context
) : RecyclerView.Adapter<FilmListAdapter.ViewHolder>() {

    // SharedPreferences lưu favorite dưới key "fav_json_{movieId}"
    private val prefs: SharedPreferences = context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderFilmBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val movie = movies[position]

        // Hiển thị thông tin phim
        holder.binding.txtTitle.text = movie.title
        holder.binding.txtScore.text = String.format("%.1f", movie.vote_average)

        // Load ảnh poster
        Glide.with(context)
            .load(ApiUtils.getImageUrl(movie.poster_path))
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.binding.imgPic)

        // Xử lý sự kiện click vào phim -> mở DetailActivity
        holder.binding.root.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("id", movie.id)
            context.startActivity(intent)
        }

        // Thiết lập trạng thái favorite dựa trên SharedPreferences
        val favKey = "fav_json_${movie.id}"
        val isFav = prefs.contains(favKey)
        // Nếu imgFavorite không null thì cập nhật màu và click listener
        val favView = holder.binding.imgFavorite
        favView.setColorFilter(ContextCompat.getColor(context, if (isFav) android.R.color.holo_red_light else android.R.color.white))
        favView.setOnClickListener {
            if (prefs.contains(favKey)) {
                prefs.edit().remove(favKey).apply()
                favView.setColorFilter(ContextCompat.getColor(context, android.R.color.white))
                Toast.makeText(context, "Đã xóa khỏi mục yêu thích", Toast.LENGTH_SHORT).show()
            } else {
                val json = gson.toJson(movie)
                prefs.edit().putString(favKey, json).apply()
                favView.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_red_light))
                Toast.makeText(context, "Đã thêm vào mục yêu thích", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int {
        return movies.size
    }

    /**
     * ViewHolder cho item trong RecyclerView
     */
    class ViewHolder(val binding: ViewholderFilmBinding) : RecyclerView.ViewHolder(binding.root) {
        // Access views via binding, no need for findViewById
    }
}