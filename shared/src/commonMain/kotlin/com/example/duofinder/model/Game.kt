package com.example.duofinder.model

import org.jetbrains.compose.resources.DrawableResource

// A game available for selection.
/**
 * A selectable game. The stable ID identifies selection; a null image uses a placeholder.
 */
data class Game(
    val id: Int,
    val name: String,
    val image: DrawableResource? = null
)
