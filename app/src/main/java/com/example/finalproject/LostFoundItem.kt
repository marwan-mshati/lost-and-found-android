package com.example.finalproject

import java.io.Serializable

data class LostFoundItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val itemType: String = "",
    val date: String = "",
    val location: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val contact: String = "",
    val userId: String = "",
    var isResolved: Boolean = false
): Serializable
