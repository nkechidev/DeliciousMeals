package com.nkechinnaji.deliciousmeals.data.model

import com.google.gson.annotations.SerializedName

/** Full category from categories.php */
data class Category(
    @SerializedName("idCategory") val idCategory: String? = null,
    @SerializedName("strCategory") val strCategory: String? = null,
    @SerializedName("strCategoryThumb") val strCategoryThumb: String? = null,
    @SerializedName("strCategoryDescription") val strCategoryDescription: String? = null,
)

/** List item from list.php?c=list */
data class CategoryListItem(
    @SerializedName("strCategory") val strCategory: String? = null,
)

/** List item from list.php?a=list */
data class AreaListItem(
    @SerializedName("strArea") val strArea: String? = null,
)

/** List item from list.php?i=list */
data class IngredientListItem(
    @SerializedName("strIngredient") val strIngredient: String? = null,
)
