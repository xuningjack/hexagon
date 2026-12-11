package com.example.android_hexagon.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android_hexagon.domain.HexCell
import com.example.android_hexagon.domain.HexGrid
import com.example.android_hexagon.domain.Point
import com.example.android_hexagon.ui.theme.LocalBoardColors
import kotlin.math.roundToInt

private const val DRAW_SCALE = 0.9f

@Composable
fun HexagonBoard(
    cells: List<HexCell>,
    isChecked: (Int) -> Boolean,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val toggle by rememberUpdatedState(onToggle)
    val colors = LocalBoardColors.current
    BoxWithConstraints(modifier) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        if (widthPx <= 0f || heightPx <= 0f) return@BoxWithConstraints

        val density = LocalDensity.current
        val paddingPx = with(density) { 8.dp.toPx() }
        val strokePx = with(density) { 1.5.dp.toPx() }
        val rings = HexGrid.ringsFor(cells.size)
        val radius = HexGrid.fitRadius(widthPx, heightPx, paddingPx, rings)
        val origin = Point(widthPx / 2f, heightPx / 2f)
        val hitRadius = radius * DRAW_SCALE
        if (radius <= 0f) return@BoxWithConstraints

        val fontScale = density.fontScale
        val radiusDp = with(density) { radius.toDp() }
        val visualTextDp = (radiusDp.value * 0.22f * fontScale)
            .coerceAtMost(radiusDp.value * 0.32f)
            .coerceAtLeast(8f)
        val labelBoxPx = radius * 1.15f

        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(cells, origin, hitRadius) {
                    detectTapGestures { offset ->
                        val hit = HexGrid.hitTest(
                            cells,
                            Point(offset.x, offset.y),
                            origin,
                            hitRadius,
                        )
                        if (hit != null) toggle(hit.index)
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                cells.forEach { cell ->
                    val center = HexGrid.center(cell.axial, origin, radius)
                    val vertices = HexGrid.flatTopVertices(center, radius * DRAW_SCALE)
                    val path = Path().apply {
                        moveTo(vertices[0].x, vertices[0].y)
                        for (index in 1 until vertices.size) {
                            lineTo(vertices[index].x, vertices[index].y)
                        }
                        close()
                    }
                    val checked = isChecked(cell.index)
                    drawPath(path, if (checked) colors.selectedFill else colors.cellFill)
                    drawPath(
                        path,
                        if (checked) colors.selectedStroke else colors.cellStroke,
                        style = Stroke(width = strokePx),
                    )
                }
            }

            cells.forEach { cell ->
                val center = HexGrid.center(cell.axial, origin, radius)
                val checked = isChecked(cell.index)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (center.x - labelBoxPx / 2f).roundToInt(),
                                (center.y - labelBoxPx / 2f).roundToInt(),
                            )
                        }
                        .size(with(density) { labelBoxPx.toDp() })
                        .semantics(mergeDescendants = true) {
                            role = Role.Button
                            selected = checked
                            stateDescription = if (checked) "已选中" else "未选中"
                            onClick {
                                toggle(cell.index)
                                true
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = cell.label,
                        color = if (checked) colors.selectedText else colors.cellText,
                        fontSize = (visualTextDp / fontScale).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
