package com.example.engwordmobileapp.model

data class WeekManifest(
    val weekId: String,
    val createdAt: String,
    val items: List<WordItem>
)

data class WordItem(
    val id: String,
    val word: String,
    val pos: String,
    val meaning: String,
    val example: String,
    val image: String
)

data class WeekPackageInfo(
    val zipPath: String,
    val displayName: String
)
