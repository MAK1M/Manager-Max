package com.mak1m.managermax.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val colorHex: String = "#9E9E9E",
    val iconName: String? = null,
    val isCustom: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
