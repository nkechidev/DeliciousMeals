package com.nkechinnaji.deliciousmeals.data.repository

import com.nkechinnaji.deliciousmeals.data.api.TheMealDbClient
import com.nkechinnaji.deliciousmeals.data.model.Meal
import com.nkechinnaji.deliciousmeals.data.model.Category

/**
 * Repository for TheMealDB API. Use [TheMealDbClient.api] directly for raw responses,
 * or this class for parsed lists (null-safe, empty list on no results).
 */
class TheMealDbRepository {

    private val api = TheMealDbClient.api

    suspend fun searchByName(query: String): List<Meal> =
        api.searchByName(query).body()?.meals?.filterNotNull().orEmpty()

    suspend fun searchByFirstLetter(letter: String): List<Meal> =
        api.searchByFirstLetter(letter).body()?.meals?.filterNotNull().orEmpty()

    suspend fun lookupById(mealId: String): Meal? =
        api.lookupById(mealId).body()?.meals?.firstOrNull()?.let { it }

    suspend fun getRandomMeal(): Meal? =
        api.getRandomMeal().body()?.meals?.firstOrNull()?.let { it }

    /** Latest meals (premium API with v2 + API key). */
    suspend fun getLatestMeals(): List<Meal> =
        api.getLatestMeals().body()?.meals?.filterNotNull().orEmpty()

    suspend fun getCategories(): List<Category> =
        api.getCategories().body()?.categories?.filterNotNull().orEmpty()

    suspend fun listCategoryNames(): List<String> =
        api.listCategories().body()?.meals?.mapNotNull { it?.strCategory }.orEmpty()

    suspend fun listAreaNames(): List<String> =
        api.listAreas().body()?.meals?.mapNotNull { it?.strArea }.orEmpty()

    suspend fun listIngredientNames(): List<String> =
        api.listIngredients().body()?.meals?.mapNotNull { it?.strIngredient }.orEmpty()

    suspend fun filterByIngredient(ingredient: String): List<Meal> =
        api.filterByIngredient(ingredient).body()?.meals?.filterNotNull().orEmpty()

    suspend fun filterByCategory(category: String): List<Meal> =
        api.filterByCategory(category).body()?.meals?.filterNotNull().orEmpty()

    suspend fun filterByArea(area: String): List<Meal> =
        api.filterByArea(area).body()?.meals?.filterNotNull().orEmpty()
}
