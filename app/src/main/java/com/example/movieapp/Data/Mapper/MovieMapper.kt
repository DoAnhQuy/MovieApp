package com.example.movieapp.Data.Mapper

import com.example.movieapp.Domain.Common.MovieResult
import com.example.movieapp.Domain.MovieLists.Result as MovieListResult
import com.example.movieapp.Domain.MovieLists.ResultX as MovieListResultX
import com.example.movieapp.Domain.MovieLists.ResultXX as MovieListResultXX
import com.example.movieapp.Domain.MovieLists.ResultXXX as MovieListResultXXX
import com.example.movieapp.Domain.Genres.Result as GenreResult
import com.example.movieapp.Domain.Keywords.ResultX as KeywordResultX

/**
 * Mapper để convert các domain models cũ sang MovieResult chung
 */
object MovieMapper {

    /**
     * Convert MovieList.Result sang MovieResult
     */
    fun toMovieResult(result: MovieListResult): MovieResult {
        return MovieResult(
            adult = result.adult,
            backdrop_path = result.backdrop_path,
            genre_ids = result.genre_ids,
            id = result.id,
            original_language = result.original_language,
            original_title = result.original_title,
            overview = result.overview,
            popularity = result.popularity,
            poster_path = result.poster_path,
            release_date = result.release_date,
            title = result.title,
            video = result.video,
            vote_average = result.vote_average,
            vote_count = result.vote_count
        )
    }

    /**
     * Convert MovieList.ResultX sang MovieResult
     */
    fun toMovieResult(result: MovieListResultX): MovieResult {
        return MovieResult(
            adult = result.adult,
            backdrop_path = result.backdrop_path,
            genre_ids = result.genre_ids,
            id = result.id,
            original_language = result.original_language,
            original_title = result.original_title,
            overview = result.overview,
            popularity = result.popularity,
            poster_path = result.poster_path,
            release_date = result.release_date,
            title = result.title,
            video = result.video,
            vote_average = result.vote_average,
            vote_count = result.vote_count
        )
    }

    /**
     * Convert MovieList.ResultXX sang MovieResult
     */
    fun toMovieResult(result: MovieListResultXX): MovieResult {
        return MovieResult(
            adult = result.adult,
            backdrop_path = result.backdrop_path,
            genre_ids = result.genre_ids,
            id = result.id,
            original_language = result.original_language,
            original_title = result.original_title,
            overview = result.overview,
            popularity = result.popularity,
            poster_path = result.poster_path,
            release_date = result.release_date,
            title = result.title,
            video = result.video,
            vote_average = result.vote_average,
            vote_count = result.vote_count
        )
    }

    /**
     * Convert MovieList.ResultXXX sang MovieResult
     */
    fun toMovieResult(result: MovieListResultXXX): MovieResult {
        return MovieResult(
            adult = result.adult,
            backdrop_path = result.backdrop_path,
            genre_ids = result.genre_ids,
            id = result.id,
            original_language = result.original_language,
            original_title = result.original_title,
            overview = result.overview,
            popularity = result.popularity,
            poster_path = result.poster_path,
            release_date = result.release_date,
            title = result.title,
            video = result.video,
            vote_average = result.vote_average,
            vote_count = result.vote_count
        )
    }

    /**
     * Convert Genre.Result sang MovieResult
     */
    fun toMovieResult(result: GenreResult): MovieResult {
        return MovieResult(
            adult = result.adult,
            backdrop_path = result.backdrop_path,
            genre_ids = result.genre_ids,
            id = result.id,
            original_language = result.original_language,
            original_title = result.original_title,
            overview = result.overview,
            popularity = result.popularity,
            poster_path = result.poster_path,
            release_date = result.release_date,
            title = result.title,
            video = result.video,
            vote_average = result.vote_average,
            vote_count = result.vote_count
        )
    }

    /**
     * Convert Keyword.ResultX sang MovieResult
     */
    fun toMovieResult(result: KeywordResultX): MovieResult {
        return MovieResult(
            adult = result.adult,
            backdrop_path = result.backdrop_path,
            genre_ids = result.genre_ids,
            id = result.id,
            original_language = result.original_language,
            original_title = result.original_title,
            overview = result.overview,
            popularity = result.popularity,
            poster_path = result.poster_path,
            release_date = result.release_date,
            title = result.title,
            video = result.video,
            vote_average = result.vote_average,
            vote_count = result.vote_count
        )
    }
}
