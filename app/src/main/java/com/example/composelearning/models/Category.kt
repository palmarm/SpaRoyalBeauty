package com.example.composelearning.models

sealed class Category(val route: String, val displayName: String) {
    object Massage : Category("Massage", "Massage")
    object Facial : Category("Facial", "Facial")
    object Nails : Category("Nails", "Nails")
    object HairCut : Category("Hair", "Haircut")
    object Makeup : Category("Makeup", "Makeup")
}