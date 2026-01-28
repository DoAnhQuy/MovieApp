package com.example.movieapp.Adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapp.Domain.Movies.ResultX
import com.example.movieapp.R
import com.example.movieapp.databinding.ViewholderReviewBinding
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Adapter cho danh sách đánh giá phim
 * Hiển thị các đánh giá từ người dùng với rating và nội dung
 * 
 * @param reviews Danh sách đánh giá (ResultX từ Reviews domain)
 */
class ReviewAdapter(
    private val reviews: List<ResultX>
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SuspiciousIndentation")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val review = reviews[position]
        
        holder.binding.txtAuthor.text = review.author
        holder.binding.txtContent.text = review.content
        
        // Format date
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = inputFormat.parse(review.created_at)
            holder.binding.txtDate.text = date?.let { outputFormat.format(it) } ?: review.created_at
        } catch (e: Exception) {
            holder.binding.txtDate.text = review.created_at
        }

        try {
            val rating = review.author_details.rating
                if (rating is Number && rating.toDouble() > 0) {
                    holder.binding.ratingBar.rating = (rating.toDouble() / 2).toFloat()
                    holder.binding.ratingBar.visibility = View.VISIBLE
                } else {
                    holder.binding.ratingBar.visibility = View.GONE
                }
        } catch (e: Exception) {
            holder.binding.ratingBar.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = reviews.size

    /**
     * ViewHolder cho item review trong RecyclerView
     */
    class ViewHolder(val binding: ViewholderReviewBinding) : RecyclerView.ViewHolder(binding.root)
}
