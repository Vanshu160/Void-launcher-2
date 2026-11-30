package com.voidlauncher.app.data.launch

import org.junit.Assert.assertEquals
import org.junit.Test

class GameCoordinatesTest {

    /** A 1080x2400 view with a render buffer at 50%: the window is 540x1200. */
    private fun halfScale(): GameCoordinates = GameCoordinates().apply {
        setView(1080, 2400)
        setWindow(540, 1200)
    }

    @Test
    fun theFourCornersMapToTheFourCorners() {
        val c = halfScale()
        assertEquals(0f, c.viewToWindowX(0f), 1e-4f)
        assertEquals(0f, c.viewToWindowY(0f), 1e-4f)
        assertEquals(540f, c.viewToWindowX(1080f), 1e-4f)
        assertEquals(1200f, c.viewToWindowY(2400f), 1e-4f)
        assertEquals(540f, c.viewToWindowX(1080f), 1e-4f)
    }

    @Test
    fun theCentreMapsToTheCentre() {
        val c = halfScale()
        assertEquals(270f, c.viewToWindowX(540f), 1e-4f)
        assertEquals(600f, c.viewToWindowY(1200f), 1e-4f)
    }

    @Test
    fun aViewPointConvertsToWindowAndBackToTheSamePoint() {
        val c = halfScale()
        val window = c.viewToWindowX(123f).toDouble()
        assertEquals(123.0, c.windowToViewX(window), 1e-3)
        val windowY = c.viewToWindowY(987f).toDouble()
        assertEquals(987.0, c.windowToViewY(windowY), 1e-3)
    }

    @Test
    fun aFullScaleSurfaceIsIdentity() {
        val c = GameCoordinates().apply {
            setView(1080, 2400)
            setWindow(1080, 2400)
        }
        assertEquals(400f, c.viewToWindowX(400f), 1e-4f)
        assertEquals(1700f, c.viewToWindowY(1700f), 1e-4f)
    }

    @Test
    fun relativeDistancesScaleTheSameWayAsPoints() {
        val c = halfScale()
        assertEquals(50f, c.viewDeltaToWindowX(100f), 1e-4f)
        assertEquals(50f, c.viewDeltaToWindowY(100f), 1e-4f)
    }

    @Test
    fun withoutBothSizesThePointIsUnchanged() {
        val c = GameCoordinates()
        assertEquals(42f, c.viewToWindowX(42f), 1e-4f)
        assertEquals(42.0, c.windowToViewX(42.0), 1e-6)
    }
}
