package com.example.duofinder.models

import org.jetbrains.compose.resources.DrawableResource


/**
 * A selectable game. The stable ID identifies selection; a null image uses a placeholder.
 */
data class Game(
    val id: Int,
    val name: String,
    val image: DrawableResource? = null
){
    fun contains(element: List<Game>): Boolean{

        return TODO("Provide the return value")
    }
}