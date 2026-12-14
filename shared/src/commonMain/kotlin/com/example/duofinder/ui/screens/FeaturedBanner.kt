package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.animation.Crossfade
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.duofinder.ui.components.DuoIcon
import com.example.duofinder.ui.components.GameArtwork
import com.example.duofinder.ui.theme.Violet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.Game

/**
 * Pairs featured games with captions by stable ID so reordering the catalog does not change the
 * slides.
 */
@Composable
internal fun FeaturedBanner(games: List<Game>, find: (String?) -> Unit) {
    val slides = remember(games) {
        val captions = linkedMapOf(
            -5 to "Squad up for your next drop.",
            -6 to "Find a teammate for your next match.",
            -1 to "Build a world together."
        )
        captions.mapNotNull { (id, caption) ->
            val game = games.firstOrNull { it.id == id } ?: return@mapNotNull null
            game to caption
        }
    }
    if (slides.isEmpty()) return
    var slide by rememberSaveable { mutableStateOf(0) }
    val (game, caption) = slides[slide.coerceIn(slides.indices)]
    Surface(shape = MaterialTheme.shapes.extraLarge, color = Color(0xFF201735), contentColor = Color.White) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 620.dp
            Crossfade(targetState = game, modifier = Modifier.matchParentSize()) { featuredGame ->
                GameArtwork(featuredGame, Modifier.fillMaxSize())
            }
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                listOf(Color(0xFF1B1534), Color(0xBF201735), Color(0x10201735))
            )))
            Column(Modifier.fillMaxWidth().padding(if (wide) 38.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("✦   FEATURED GAME", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE2D7FF))
                Text(game.name, style = if (wide) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                Text(caption)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = { find(game.name) }, shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = Violet, contentColor = Color.White)) {
                        DuoIcon("Friends")
                        Text("  Find players")
                    }
                    Row {
                        FilledTonalIconButton(onClick = {
                            slide = if (slide <= 0) slides.lastIndex else slide - 1
                        }) {
                            DuoIcon("Back", "Previous game")
                        }
                        FilledTonalIconButton(onClick = {
                            slide = if (slide >= slides.lastIndex) 0 else slide + 1
                        }) {
                            DuoIcon("Next", "Next game")
                        }
                    }
                }
            }
        }
    }
}
