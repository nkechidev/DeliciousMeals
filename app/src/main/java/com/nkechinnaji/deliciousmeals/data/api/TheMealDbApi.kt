package com.nkechinnaji.deliciousmeals.data.api

import com.nkechinnaji.deliciousmeals.data.model.AreaListResponse
import com.nkechinnaji.deliciousmeals.data.model.CategoriesResponse
import com.nkechinnaji.deliciousmeals.data.model.CategoryListResponse
import com.nkechinnaji.deliciousmeals.data.model.IngredientListResponse
import com.nkechinnaji.deliciousmeals.data.model.MealsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * TheMealDB API service.
 * Base URL must include API key: https://www.themealdb.com/api/json/v2/{apiKey}/
 */
interface TheMealDbApi {

    /** Latest meals (premium). */
    @GET("latest.php")
    suspend fun getLatestMeals(): Response<MealsResponse>

    /** Search meals by name: ?s=meal_name */
    @GET("search.php")
    suspend fun searchByName(@Query("s") query: String): Response<MealsResponse>

    /** List meals by first letter: ?f=letter */
    @GET("search.php")
    suspend fun searchByFirstLetter(@Query("f") letter: String): Response<MealsResponse>

    /** Lookup full meal details by id: ?i=meal_id */
    @GET("lookup.php")
    suspend fun lookupById(@Query("i") mealId: String): Response<MealsResponse>

    /** Get a single random meal */
    @GET("random.php")
    suspend fun getRandomMeal(): Response<MealsResponse>

    /** List all meal categories (full details) */
    @GET("categories.php")
    suspend fun getCategories(): Response<CategoriesResponse>

    /** List category names: ?c=list */
    @GET("list.php")
    suspend fun listCategories(@Query("c") list: String = "list"): Response<CategoryListResponse>

    /** List area/cuisine names: ?a=list */
    @GET("list.php")
    suspend fun listAreas(@Query("a") list: String = "list"): Response<AreaListResponse>

    /** List ingredient names: ?i=list */
    @GET("list.php")
    suspend fun listIngredients(@Query("i") list: String = "list"): Response<IngredientListResponse>

    /** Filter by main ingredient: ?i=ingredient_name */
    @GET("filter.php")
    suspend fun filterByIngredient(@Query("i") ingredient: String): Response<MealsResponse>

    /** Filter by category: ?c=category */
    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): Response<MealsResponse>

    /** Filter by area/cuisine: ?a=area */
    @GET("filter.php")
    suspend fun filterByArea(@Query("a") area: String): Response<MealsResponse>
}
