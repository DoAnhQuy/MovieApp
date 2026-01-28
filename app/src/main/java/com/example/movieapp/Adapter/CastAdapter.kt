package com.example.movieapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.Domain.Movies.CastMember
import com.example.movieapp.R
import com.example.movieapp.Utils.ApiUtils
import com.example.movieapp.databinding.ViewholderCastBinding

/**
 * Adapter hiển thị danh sách diễn viên (ảnh + tên)
 */
class CastAdapter(
    private val cast: List<CastMember>
) : RecyclerView.Adapter<CastAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderCastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val member = cast[position]
        holder.binding.txtCastName.text = member.name
        val profilePath = member.profile_path
        val imageUrl = ApiUtils.getImageUrl(profilePath)
        if (imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_person_24)
                .into(holder.binding.imgCast)
        } else {
            holder.binding.imgCast.setImageResource(R.drawable.ic_person_24)
        }
    }

    override fun getItemCount(): Int = cast.size

    class ViewHolder(val binding: ViewholderCastBinding) : RecyclerView.ViewHolder(binding.root)
}


