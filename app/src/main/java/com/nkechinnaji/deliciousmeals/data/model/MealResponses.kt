package com.nkechinnaji.deliciousmeals.data.model

import com.google.gson.annotations.SerializedName

/** Wrapper for endpoints that return a "meals" array (search, lookup, filter, random). */
data class MealsResponse(
    @SerializedName("meals") val meals: List<Meal?>? = null,
)

/** Wrapper for categories.php (returns "categories" array). */
data class CategoriesResponse(
    @SerializedName("categories") val categories: List<Category?>? = null,
)

/** Wrapper for list.php?c=list (returns "meals" array of { strCategory }). */
data class CategoryListResponse(
    @SerializedName("meals") val meals: List<CategoryListItem?>? = null,
)

/** Wrapper for list.php?a=list (returns "meals" array of { strArea }). */
data class AreaListResponse(
    @SerializedName("meals") val meals: List<AreaListItem?>? = null,
)

/** Wrapper for list.php?i=list (returns "meals" array of { strIngredient }). */
data class IngredientListResponse(
    @SerializedName("meals") val meals: List<IngredientListItem?>? = null,
)
