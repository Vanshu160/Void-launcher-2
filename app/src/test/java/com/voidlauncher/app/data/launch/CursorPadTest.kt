package com.voidlauncher.app.data.launch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CursorPadTest {

    @Test
    fun movingKeepsThePadOnScreen() {
        CursorPad.moveTo(-1f, 2f)
        assertEquals(0.05f, CursorPad.state.value.x, 1e-6f)
        assertEquals(0.95f, CursorPad.state.value.y, 1e-6f)
    }

    @Test
    fun aPlaceInsideTheScreenIsKeptAsGiven() {
        CursorPad.moveTo(0.5f, 0.25f)
        assertEquals(0.5f, CursorPad.state.value.x, 1e-6f)
        assertEquals(0.25f, CursorPad.state.value.y, 1e-6f)
    }

    @Test
    fun sizeAndOpacityAreClamped() {
        CursorPad.setScale(10f)
        assertEquals(CursorPad.MAX_SCALE, CursorPad.state.value.scale, 1e-6f)
        CursorPad.setScale(0f)
        assertEquals(CursorPad.MIN_SCALE, CursorPad.state.value.scale, 1e-6f)
        CursorPad.setOpacity(0f)
        assertEquals(CursorPad.MIN_OPACITY, CursorPad.state.value.opacity, 1e-6f)
        CursorPad.setOpacity(5f)
        assertEquals(CursorPad.MAX_OPACITY, CursorPad.state.value.opacity, 1e-6f)
    }

    @Test
    fun radiusGrowsWithTheScaleAndTheShorterSide() {
        val small = CursorPadGeometry.radiusPx(1080, 2400, 0.6f)
        val normal = CursorPadGeometry.radiusPx(1080, 2400, 1f)
        val large = CursorPadGeometry.radiusPx(1080, 2400, 1.6f)
        assertTrue(small < normal && normal < large)
        // The shorter side is the width here, so a wider view gives the same radius as its height would.
        assertEquals(normal, CursorPadGeometry.radiusPx(2400, 1080, 1f), 1e-3f)
    }

    @Test
    fun aTouchInsideTheDrawnCircleHitsAndOutsideDoesNot() {
        val state = CursorPad.State(x = 0.5f, y = 0.5f, scale = 1f, opacity = 0.7f)
        val radius = CursorPadGeometry.radiusPx(1000, 2000, 1f)
        assertTrue(CursorPadGeometry.hit(500f, 1000f, state, 1000, 2000))
        assertTrue(CursorPadGeometry.hit(500f + radius - 1f, 1000f, state, 1000, 2000))
        assertFalse(CursorPadGeometry.hit(500f + radius + 5f, 1000f, state, 1000, 2000))
        assertFalse(CursorPadGeometry.hit(0f, 0f, state, 1000, 2000))
    }

    @Test
    fun aViewWithoutASizeNeverHits() {
        val state = CursorPad.State(x = 0.5f, y = 0.5f, scale = 1f, opacity = 0.7f)
        assertFalse(CursorPadGeometry.hit(0f, 0f, state, 0, 0))
    }
}
