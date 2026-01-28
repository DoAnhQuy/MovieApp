package com.example.movieapp.Domain.Movies

data class Images(
    val backdrops: List<Backdrop>,
    val id: Int,
    val logos: List<Logo>,
    val posters: List<Poster>
)