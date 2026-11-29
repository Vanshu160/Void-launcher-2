package com.voidlauncher.app.data.launch

import com.voidlauncher.app.data.AppPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Where the Click button sits on the game screen, as fractions of the view's width and height. It is moved by dragging
 * it in the layout editor. The new place is saved when the drag ends, so it is kept across launches.
 *
 * Moving it only changes where it is drawn. The Click button still presses the left button at the cursor.
 */
object CursorButton {

    const val MIN = 0.05f
    const val MAX = 0.95f

    private const val KEY_X = "cursor.click.x"
    private const val KEY_Y = "cursor.click.y"
    private const val DEFAULT_X = 0.90f
    private const val DEFAULT_Y = 0.40f

    data class Spot(val x: Float, val y: Float)

    private val spotState = MutableStateFlow(Spot(DEFAULT_X, DEFAULT_Y))

    /** The centre of the Click button, as fractions of the view. */
    val spot: StateFlow<Spot> = spotState.asStateFlow()

    /** Reads the saved place. Call after AppPrefs.init. */
    fun reload() {
        val x = AppPrefs.float(KEY_X, DEFAULT_X).coerceIn(MIN, MAX)
        val y = AppPrefs.float(KEY_Y, DEFAULT_Y).coerceIn(MIN, MAX)
        spotState.value = Spot(x, y)
    }

    /** Moves the button in memory while it is dragged. Values are clamped so the button stays on screen. */
    fun move(x: Float, y: Float) {
        spotState.value = Spot(x.coerceIn(MIN, MAX), y.coerceIn(MIN, MAX))
    }

    /** Saves the current place. */
    fun save() {
        val current = spotState.value
        AppPrefs.edit { editor ->
            editor.putFloat(KEY_X, current.x)
            editor.putFloat(KEY_Y, current.y)
        }
    }

    /** Puts the button back at its original place and saves it. */
    fun resetToDefault() {
        move(DEFAULT_X, DEFAULT_Y)
        save()
    }
}
