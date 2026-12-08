package com.example.data.models

enum class FloatingShape(val id: String, val displayName: String) {
    SPHERE("sphere", "Orb"),
    PILL_BAR("pill_bar", "Pill"),
    SQUIRCLE("squircle", "Soft Square"),
    DIAMOND("diamond", "Diamond");

    companion object {
        fun fromId(id: String): FloatingShape {
            return entries.find { it.id == id } ?: PILL_BAR
        }
    }
}
