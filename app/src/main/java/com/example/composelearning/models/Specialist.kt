package com.example.composelearning.models

import androidx.annotation.DrawableRes

data class Specialist(
    val id: Int,
    val name: String,
    @DrawableRes val photoRes: Int
)
