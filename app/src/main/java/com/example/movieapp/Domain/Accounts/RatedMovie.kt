package com.example.movieapp.Domain.Accounts

data class RatedMovie(
    val page: Int,
    val results: List<Any>,
    val total_pages: Int,
    val total_results: Int
)