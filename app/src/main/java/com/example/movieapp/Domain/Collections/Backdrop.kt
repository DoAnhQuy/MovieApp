package com.example.movieapp.Domain.Collections

data class Backdrop(
    val aspect_ratio: Double,
    val file_path: String,
    val height: Int,
    val iso_3166_1: String,
    val iso_639_1: String,
    val vote_average: Double,
    val vote_count: Int,
    val width: Int
)