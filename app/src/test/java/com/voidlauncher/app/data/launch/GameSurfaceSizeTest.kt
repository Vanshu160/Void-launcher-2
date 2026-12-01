package com.voidlauncher.app.data.launch

import org.junit.Assert.assertEquals
import org.junit.Test

class GameSurfaceSizeTest {

    @Test
    fun fullScaleKeepsTheViewSize() {
        assertEquals(1080 to 2400, GameSurfaceSize.bufferFor(1080, 2400, 1f))
    }

    @Test
    fun halfScaleHalvesBothDimensionsAndKeepsTheAspectRatio() {
        assertEquals(540 to 1200, GameSurfaceSize.bufferFor(1080, 2400, 0.5f))
    }

    @Test
    fun scaleOutsideTheSettingRangeIsClamped() {
        assertEquals(540 to 1200, GameSurfaceSize.bufferFor(1080, 2400, 0.1f))
        assertEquals(1080 to 2400, GameSurfaceSize.bufferFor(1080, 2400, 3f))
    }

    @Test
    fun tinyViewsNeverGoBelowTwoPixels() {
        assertEquals(2 to 2, GameSurfaceSize.bufferFor(1, 1, 0.5f))
    }
}
