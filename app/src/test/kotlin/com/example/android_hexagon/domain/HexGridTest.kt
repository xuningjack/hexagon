package com.example.android_hexagon.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class HexGridTest {

    @Test
    fun nineteenLabelsMatchTheOriginalButtons() {
        val cells = HexGrid.cells()
        assertEquals(19, cells.size)
        cells.forEachIndexed { index, cell ->
            assertEquals(index, cell.index)
            assertEquals("婚礼$index", cell.label)
        }
    }

    @Test
    fun ringDistanceMatchesAxialRings() {
        val cells = HexGrid.cells()
        assertEquals(0, HexGrid.axialDistance(cells[0].axial))
        (1..6).forEach { assertEquals(1, HexGrid.axialDistance(cells[it].axial)) }
        (7..18).forEach { assertEquals(2, HexGrid.axialDistance(cells[it].axial)) }
    }

    @Test
    fun centersMatchLegacyComputerPoint() {
        val radius = 1.0
        val legacy = legacyCenters(radius)
        val cells = HexGrid.cells()
        assertEquals(legacy.size, cells.size)
        cells.forEachIndexed { index, cell ->
            val point = HexGrid.center(cell.axial, Point(0f, 0f), radius.toFloat())
            assertEquals(legacy[index].first, point.x.toDouble(), 1e-4)
            assertEquals(legacy[index].second, point.y.toDouble(), 1e-4)
        }
    }

    @Test
    fun neighborsTileEdgeToEdge() {
        val cells = HexGrid.cells()
        val origin = Point(0f, 0f)
        val radius = 20f
        val center = HexGrid.center(cells[0].axial, origin, radius)
        val above = HexGrid.center(cells[1].axial, origin, radius)
        val distance = kotlin.math.hypot(center.x - above.x, center.y - above.y)
        assertEquals(sqrt(3.0) * radius, distance.toDouble(), 0.05)
    }

    @Test
    fun hitTestPicksCenterAndTopCell() {
        val cells = HexGrid.cells()
        val origin = Point(200f, 300f)
        val radius = 24f
        assertEquals(0, HexGrid.hitTest(cells, origin, origin, radius)?.index)
        val top = HexGrid.center(cells[1].axial, origin, radius)
        assertEquals(1, HexGrid.hitTest(cells, top, origin, radius)?.index)
        assertNull(HexGrid.hitTest(cells, Point(0f, 0f), origin, radius))
    }

    @Test
    fun boundingBoxCornerIsOutsideTheHex() {
        val center = Point(0f, 0f)
        val radius = 10f
        assertTrue(HexGrid.contains(center, center, radius))
        val corner = Point(radius, (sqrt(3.0) / 2.0 * radius).toFloat())
        assertTrue(!HexGrid.contains(corner, center, radius))
    }

    @Test
    fun fitRadiusUsesTheTighterAxis() {
        val wide = HexGrid.fitRadius(width = 8f, height = 1000f, padding = 0f, rings = 2)
        assertEquals(1f, wide, 0.001f)
        val heightLimit = (5.0 * sqrt(3.0)).toFloat()
        val tall = HexGrid.fitRadius(width = 1000f, height = heightLimit, padding = 0f, rings = 2)
        assertEquals(1f, tall, 0.001f)
        assertEquals(0f, HexGrid.fitRadius(10f, 10f, padding = 20f, rings = 2), 0f)
    }

    @Test
    fun selectionMessageMatchesJavaConcatenation() {
        assertEquals("婚礼6true", selectionMessage("婚礼6", true))
        assertEquals("婚礼6false", selectionMessage("婚礼6", false))
    }

    /**
     * Oracle copied from `SpecailView.computerPoint`: `h = radius * sqrt(3)`,
     * flat-top neighbors at `(±sqrt(3) * h / 2, ±h / 2)` and `(0, ±h)`.
     */
    private fun legacyCenters(radius: Double): List<Pair<Double, Double>> {
        val h = radius * sqrt(3.0)
        val sqrt3 = sqrt(3.0)
        val a = 0.0
        val b = 0.0
        return listOf(
            a to b,
            a to b - h,
            a + sqrt3 * h / 2 to b - h / 2,
            a + sqrt3 * h / 2 to b + h / 2,
            a to b + h,
            a - sqrt3 * h / 2 to b + h / 2,
            a - sqrt3 * h / 2 to b - h / 2,
            a to b - 2 * h,
            a + sqrt3 * h / 2 to b - 3 * h / 2,
            a + sqrt3 * h to b - h,
            a + sqrt3 * h to b,
            a + sqrt3 * h to b + h,
            a + sqrt3 * h / 2 to b + 3 * h / 2,
            a to b + 2 * h,
            a - sqrt3 * h / 2 to b + 3 * h / 2,
            a - sqrt3 * h to b + h,
            a - sqrt3 * h to b,
            a - sqrt3 * h to b - h,
            a - sqrt3 * h / 2 to b - 3 * h / 2,
        )
    }
}
