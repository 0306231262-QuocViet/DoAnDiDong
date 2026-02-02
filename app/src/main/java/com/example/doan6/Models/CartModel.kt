package com.example.doan6.Models

import java.io.Serializable
data class CartModel(
    val id: String,
    val name: String,
    val price: Long,
    val originalPrice: Long,
    val imageUrl: String,
    var quantity: Int,
    var stock: Int,
    var isSelected: Boolean = true
) : Serializable