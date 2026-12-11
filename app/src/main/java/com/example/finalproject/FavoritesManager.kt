package com.example.finalproject

import android.content.Context
import android.content.SharedPreferences

object FavoritesManager {

    private const val PREF_NAME = "favorites_pref"
    private const val KEY_FAVORITES = "favorite_ids"
    private lateinit var sharedPreferences: SharedPreferences

    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun addFavorite(itemId: String) {
        val favorites = getFavorites().toMutableSet()
        favorites.add(itemId)
        saveFavorites(favorites)
    }

    fun removeFavorite(itemId: String) {
        val favorites = getFavorites().toMutableSet()
        favorites.remove(itemId)
        saveFavorites(favorites)
    }

    fun isFavorited(itemId: String): Boolean {
        return getFavorites().contains(itemId)
    }

    fun getFavorites(): Set<String> {
        return sharedPreferences.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    private fun saveFavorites(favorites: Set<String>) {
        sharedPreferences.edit().putStringSet(KEY_FAVORITES, favorites).apply()
    }
}
