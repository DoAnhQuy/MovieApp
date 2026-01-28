package com.example.movieapp.Adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.Domain.Genres.Genre
import com.example.movieapp.databinding.ViewholderGenreBinding

/**
 * Adapter cho danh sách thể loại phim
 * Hiển thị các thể loại và highlight thể loại được chọn
 * 
 * @param genres Danh sách thể loại
 * @param onGenreClick Callback khi click vào một thể loại
 */
class GenreAdapter(
    private val genres: List<Genre>,
    private val onGenreClick: (Genre) -> Unit
) : RecyclerView.Adapter<GenreAdapter.ViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderGenreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val genre = genres[position]
        holder.binding.genreTitle.text = genre.name

        // Highlight selected genre
        if (selectedPosition == position) {
            holder.binding.root.setBackgroundResource(com.example.movieapp.R.drawable.genre_selected_background)
        } else {
            holder.binding.root.setBackgroundResource(com.example.movieapp.R.drawable.genre_background)
        }

        holder.binding.root.setOnClickListener {
            val previousSelected = selectedPosition
            selectedPosition = position
            notifyItemChanged(previousSelected)
            notifyItemChanged(selectedPosition)
            onGenreClick(genre)
        }
    }

    override fun getItemCount(): Int = genres.size

    class ViewHolder(val binding: ViewholderGenreBinding) : RecyclerView.ViewHolder(binding.root)
}
