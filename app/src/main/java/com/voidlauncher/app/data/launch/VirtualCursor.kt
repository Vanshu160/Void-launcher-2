package com.voidlauncher.app.data.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The on-screen pointer shown in Minecraft's menus. Its position is in view pixels, the space the overlay draws in and
 * the space touches arrive in. [GameInput] converts GLFW's window position to view pixels through [GameCoordinates]
 * before publishing it, so the arrow sits where a click lands at any render scale. [GameInput] writes the position on the
 * main thread and the cursor overlay reads it.
 *
 * The cursor is shown by default. The Cursor on/off button turns it off, and then a tap moves the cursor to the finger
 * and clicks there, as the touch controls did before the cursor existed.
 */
object VirtualCursor {

    data class Position(val x: Float, val y: Float)

    private val visibleState = MutableStateFlow(true)

    /** True while the arrow is drawn and finger movement moves it. */
    val visible: StateFlow<Boolean> = visibleState.asStateFlow()

    private val positionState = MutableStateFlow(Position(0f, 0f))

    /** Where the arrow's tip is, in game-surface pixels. */
    val position: StateFlow<Position> = positionState.asStateFlow()

    fun toggle() {
        visibleState.value = !visibleState.value
    }

    /** Called by [GameInput] whenever the cursor moves. Main thread only. */
    fun publish(x: Double, y: Double) {
        positionState.value = Position(x.toFloat(), y.toFloat())
    }
}
