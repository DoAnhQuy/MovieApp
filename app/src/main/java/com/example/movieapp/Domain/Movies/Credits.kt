package com.example.movieapp.Domain.Movies

data class Credits(
    val id: Int,
    val cast: List<CastMember>
)

data class CastMember(
    val cast_id: Int?,
    val character: String?,
    val credit_id: String?,
    val gender: Int?,
    val id: Int,
    val name: String,
    val order: Int?,
    val profile_path: String?
)


