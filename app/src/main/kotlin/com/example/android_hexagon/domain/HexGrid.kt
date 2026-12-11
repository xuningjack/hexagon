package com.example.android_hexagon.domain

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Flat-top hex grid. Ring 0 is the center. Each later ring walks clockwise
 * from the cell directly above the center, which is the order hardcoded in
 * the old `SpecailView.computerPoint`.
 */
data class Axial(val q: Int, val r: Int)

data class Point(val x: Float, val y: Float)

data class HexCell(
    val index: Int,
    val label: String,
    val axial: Axial,
)

object HexGrid {
    const val CELL_COUNT = 19

    private val clockwise = arrayOf(
        Axial(1, 0),
        Axial(0, 1),
        Axial(-1, 1),
        Axial(-1, 0),
        Axial(0, -1),
        Axial(1, -1),
    )

    fun defaultLabels(): List<String> = List(CELL_COUNT) { "婚礼$it" }

    fun cells(labels: List<String> = defaultLabels()): List<HexCell> {
        val axes = axialCoords(labels.size)
        return labels.mapIndexed { index, label ->
            HexCell(index, label, axes[index])
        }
    }

    fun ringsFor(count: Int): Int {
        if (count <= 1) return 0
        var ring = 0
        var capacity = 1
        while (capacity < count) {
            ring += 1
            capacity += 6 * ring
        }
        return ring
    }

    fun axialCoords(count: Int): List<Axial> {
        if (count <= 0) return emptyList()
        val coords = ArrayList<Axial>(count)
        coords.add(Axial(0, 0))
        var ring = 1
        while (coords.size < count) {
            var q = 0
            var r = -ring
            for (step in clockwise) {
                repeat(ring) {
                    if (coords.size < count) {
                        coords.add(Axial(q, r))
                    }
                    q += step.q
                    r += step.r
                }
            }
            ring += 1
        }
        return coords
    }

    fun center(axial: Axial, origin: Point, radius: Float): Point {
        val x = origin.x + radius * 1.5f * axial.q
        val y = origin.y + radius * SQRT3 * (axial.r + axial.q / 2f)
        return Point(x, y)
    }

    /**
     * Largest flat-top radius whose full honeycomb stays inside the padded box.
     * Ring [rings] reaches `1.5 * rings + 1` radii horizontally and
     * `sqrt(3) * (rings + 0.5)` radii vertically.
     */
    fun fitRadius(width: Float, height: Float, padding: Float, rings: Int): Float {
        val innerWidth = width - padding * 2f
        val innerHeight = height - padding * 2f
        if (innerWidth <= 0f || innerHeight <= 0f) return 0f
        val widthRadius = innerWidth / (3f * rings + 2f)
        val heightRadius = innerHeight / (SQRT3 * (2f * rings + 1f))
        return minOf(widthRadius, heightRadius)
    }

    fun flatTopVertices(center: Point, radius: Float): List<Point> {
        return List(6) { index ->
            val angle = Math.toRadians((60.0 * index))
            Point(
                x = center.x + radius * cos(angle).toFloat(),
                y = center.y + radius * sin(angle).toFloat(),
            )
        }
    }

    fun contains(point: Point, center: Point, radius: Float): Boolean {
        if (radius <= 0f) return false
        val dx = abs(point.x - center.x)
        val dy = abs(point.y - center.y)
        val slop = radius * 0.001f
        return dx <= radius + slop &&
            dy <= SQRT3 / 2f * radius + slop &&
            SQRT3 * dx + dy <= SQRT3 * radius + slop
    }

    fun hitTest(cells: List<HexCell>, point: Point, origin: Point, radius: Float): HexCell? {
        if (radius <= 0f) return null
        return cells
            .asSequence()
            .map { cell -> cell to center(cell.axial, origin, radius) }
            .filter { (_, center) -> contains(point, center, radius) }
            .minByOrNull { (_, center) -> hypot(point.x - center.x, point.y - center.y) }
            ?.first
    }

    fun axialDistance(axial: Axial): Int {
        val s = -axial.q - axial.r
        return maxOf(abs(axial.q), abs(axial.r), abs(s))
    }

    private val SQRT3 = sqrt(3f)
}

/** Original Java toast text: `text + checked`, with no separator. */
fun selectionMessage(label: String, checked: Boolean): String = label + checked
