package com.example.myapplication.data.remote.dto

import com.squareup.moshi.Json

data class PagedResponseDto<T>(
    val page: Int,
    val results: List<T>,
    @Json(name = "total_pages") val totalPages: Int
)