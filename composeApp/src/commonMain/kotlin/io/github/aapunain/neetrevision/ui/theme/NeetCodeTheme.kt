package io.github.aapunain.neetrevision.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.aapunain.neetrevision.model.Difficulty

/** Colors taken from neetcode.io's dark theme CSS variables. Change them here only. */
object NeetCodeColors {
    val Background = Color(0xFF1E1E1F)
    val Surface = Color(0xFF262628)
    val SurfaceRow = Color(0xFF202022)
    val Border = Color(0xFF393939)
    val TextPrimary = Color(0xFFF3F3F3)
    val TextMuted = Color(0xFFB9B9B9)
    val Primary = Color(0xFF7C86FF)
    val Solved = Color(0xFF00BC7D)
    val Easy = Color(0xCC48C78E)
    val Medium = Color(0xCCF5A623)
    val Hard = Color(0xCCF87171)
    val Error = Color(0xFFF87171)

    fun difficulty(difficulty: Difficulty): Color =
        when (difficulty) {
            Difficulty.EASY -> Easy
            Difficulty.MEDIUM -> Medium
            Difficulty.HARD -> Hard
        }
}

@Composable
fun NeetCodeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme =
            darkColorScheme(
                primary = NeetCodeColors.Primary,
                onPrimary = Color.White,
                background = NeetCodeColors.Background,
                onBackground = NeetCodeColors.TextPrimary,
                surface = NeetCodeColors.Surface,
                onSurface = NeetCodeColors.TextPrimary,
                surfaceVariant = NeetCodeColors.SurfaceRow,
                onSurfaceVariant = NeetCodeColors.TextMuted,
                outline = NeetCodeColors.Border,
                error = NeetCodeColors.Error,
            ),
        content = content,
    )
}
