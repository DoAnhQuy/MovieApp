package com.example.movieapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.Domain.Genres.Genre
import com.example.movieapp.databinding.ViewholderGenreBinding

class GenreListAdapter(
    private val items: List<Genre>,
    private val onClick: (Genre) -> Unit
) : RecyclerView.Adapter<GenreListAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ViewholderGenreBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(genre: Genre) {
            binding.genreTitle.text = genre.name
            binding.root.setOnClickListener { onClick(genre) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderGenreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}