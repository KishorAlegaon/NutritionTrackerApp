package com.example.healthtracker

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.healthtracker.R

object FoodRepository {

    fun loadFoods(context: Context): List<FoodItemModel> {
        val inputStream = context.resources.openRawResource(R.raw.food_master)
        val json = inputStream.bufferedReader().use { it.readText() }

        val type = object : TypeToken<List<FoodItemModel>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun getFoodsForSlot(
        context: Context,
        slot: MealSlot
    ): List<FoodItemModel> {

        val allFoods = loadFoods(context)

        return allFoods.filter {
            it.category.equals(slot.name.lowercase(), ignoreCase = true)
        }
    }
}