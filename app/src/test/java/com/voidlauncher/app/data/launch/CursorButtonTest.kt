package com.voidlauncher.app.data.launch

import org.junit.Assert.assertEquals
import org.junit.Test

class CursorButtonTest {

    @Test
    fun movingKeepsTheButtonOnScreen() {
        CursorButton.move(-1f, 2f)
        assertEquals(CursorButton.MIN, CursorButton.spot.value.x, 1e-6f)
        assertEquals(CursorButton.MAX, CursorButton.spot.value.y, 1e-6f)
    }

    @Test
    fun aPlaceInsideTheScreenIsKeptAsGiven() {
        CursorButton.move(0.5f, 0.25f)
        assertEquals(0.5f, CursorButton.spot.value.x, 1e-6f)
        assertEquals(0.25f, CursorButton.spot.value.y, 1e-6f)
    }
}
