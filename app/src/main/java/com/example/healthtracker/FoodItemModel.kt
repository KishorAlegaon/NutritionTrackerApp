package com.example.healthtracker

data class FoodItemModel(
    val id: Int,
    val name: String,
    val category: String,
    val calories: Int,
    val protein: Double,
    val fiber: Double,
    val unit: String
)