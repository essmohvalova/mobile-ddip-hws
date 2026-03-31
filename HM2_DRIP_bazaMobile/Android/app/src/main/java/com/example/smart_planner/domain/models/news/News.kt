package com.example.smart_planner.domain.models.news

import java.util.Date

data class News(
    val id: String,
    val title: String,
    val abstract: String,
    val source: String,
    val publishedDate: Date,
    val imageUrl: String?,
    val url: String
)