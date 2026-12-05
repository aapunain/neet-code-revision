package io.github.aapunain.neetrevision.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aapunain.neetrevision.domain.QuestionItem
import io.github.aapunain.neetrevision.ui.theme.NeetCodeColors

/** One question: status check on the left, title link to NeetCode, difficulty, and the mark-done button on the right. */
@Composable
fun QuestionRow(
    item: QuestionItem,
    showAction: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val rowBackground = if (item.isDone) NeetCodeColors.Solved.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant
    Row(
        Modifier
            .fillMaxWidth()
            .background(rowBackground)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        StatusCheck(item.isDone)
        TitleLink(item.question.title, onOpen, Modifier.weight(1f))
        Text(
            item.question.difficulty.label,
            color = NeetCodeColors.difficulty(item.question.difficulty),
            fontSize = 13.sp,
            modifier = Modifier.widthIn(min = 56.dp),
        )
        if (showAction) {
            if (item.isDone) {
                TextButton(onClick = onToggle, modifier = Modifier.widthIn(min = 112.dp)) {
                    Text("Undo", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                OutlinedButton(
                    onClick = onToggle,
                    modifier = Modifier.widthIn(min = 112.dp),
                    border = BorderStroke(1.dp, NeetCodeColors.Solved.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeetCodeColors.Solved),
                ) { Text("Mark done", fontSize = 13.sp) }
            }
        }
    }
}

@Composable
private fun TitleLink(
    title: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Text(
        title,
        fontSize = 15.sp,
        color = if (hovered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        textDecoration = if (hovered) TextDecoration.Underline else null,
        modifier =
            modifier
                .hoverable(interaction)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(interactionSource = interaction, indication = null, onClick = onOpen),
    )
}

/** NeetCode-style status: empty ring when pending, filled green circle with a check when done. */
@Composable
private fun StatusCheck(done: Boolean) {
    val ring = MaterialTheme.colorScheme.outline
    Canvas(Modifier.size(20.dp)) {
        val radius = size.minDimension / 2
        if (done) {
            drawCircle(NeetCodeColors.Solved, radius)
            val check =
                Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.68f)
                    lineTo(size.width * 0.73f, size.height * 0.36f)
                }
            drawPath(check, NeetCodeColors.TextPrimary, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        } else {
            drawCircle(ring, radius - 1.dp.toPx(), center = Offset(size.width / 2, size.height / 2), style = Stroke(1.5.dp.toPx()))
        }
    }
}
