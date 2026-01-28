package com.example.movieapp.Domain.Collections

data class Details(
    val backdrop_path: String,
    val id: Int,
    val name: String,
    val original_language: String,
    val original_name: String,
    val overview: String,
    val parts: List<Part>,
    val poster_path: String
)