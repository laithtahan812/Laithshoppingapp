package com.laith.lab5

data class Order(
    val id: Int,
    val items: List<CartItemModel>,
    val total: Double,
    val refunded: Boolean,
    val date: Long
)
