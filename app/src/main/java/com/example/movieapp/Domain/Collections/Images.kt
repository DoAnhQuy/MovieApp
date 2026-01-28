package com.example.movieapp.Domain.Collections

data class Images(
    val backdrops: List<Backdrop>,
    val id: Int,
    val posters: List<Poster>
)