package com.example.healthtracker

data class FoodItemModel(
    val id: Int,

    val name: String,

    val category: String,

    val calories: Double,
    val protein: Double,
    val fiber: Double,

    val carbs: Double,
    val fat: Double,

    val unit: String,

    val preferredSlots: List<String>,
    val secondarySlots: List<String>
)