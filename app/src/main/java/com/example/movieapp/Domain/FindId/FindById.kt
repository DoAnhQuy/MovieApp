package com.example.movieapp.Domain.FindId

data class FindById(
    val movie_results: List<Any>,
    val person_results: List<Any>,
    val tv_episode_results: List<Any>,
    val tv_results: List<Any>,
    val tv_season_results: List<Any>
)