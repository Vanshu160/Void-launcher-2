package com.voidlauncher.app.data.launch

import com.voidlauncher.app.data.AppPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.min
import kotlin.math.sqrt

/**
 * The floating cursor pad: a round control shown in Minecraft's menus while the cursor is on. Dragging a finger on it moves
 * the cursor by the same distance, which gives fine aim. A tap on it clicks where the cursor is.
 *
 * Its place, size and opacity are saved in AppPrefs. Its place is a fraction of the view, so it keeps its place when the
 * screen rotates. Its size is a multiple of the default size, and its opacity is applied to the drawing only.
 */
object CursorPad {

    const val MIN_SCALE = 0.6f
    const val MAX_SCALE = 1.6f
    const val MIN_OPACITY = 0.2f
    const val MAX_OPACITY = 1f
    const val DEFAULT_SCALE = 1f
    const val DEFAULT_OPACITY = 0.7f
    const val DEFAULT_X = 0.88f
    const val DEFAULT_Y = 0.62f

    /** Where the pad's centre is, as fractions of the view, with its size and opacity. */
    data class State(val x: Float, val y: Float, val scale: Float, val opacity: Float)

    private const val KEY_X = "cursor.pad.x"
    private const val KEY_Y = "cursor.pad.y"
    private const val KEY_SCALE = "cursor.pad.scale"
    private const val KEY_OPACITY = "cursor.pad.opacity"

    /** Position margin, so the pad cannot be dragged off the screen. */
    private const val MIN_POSITION = 0.05f
    private const val MAX_POSITION = 0.95f

    private val defaultState = State(DEFAULT_X, DEFAULT_Y, DEFAULT_SCALE, DEFAULT_OPACITY)
    private val stateFlow = MutableStateFlow(defaultState)

    /** The pad's current state. */
    val state: StateFlow<State> = stateFlow.asStateFlow()

    /** Reads the saved state from AppPrefs. Call after AppPrefs.init. */
    fun reload() {
        stateFlow.value = State(
            x = AppPrefs.float(KEY_X, DEFAULT_X).coerceIn(MIN_POSITION, MAX_POSITION),
            y = AppPrefs.float(KEY_Y, DEFAULT_Y).coerceIn(MIN_POSITION, MAX_POSITION),
            scale = AppPrefs.float(KEY_SCALE, DEFAULT_SCALE).coerceIn(MIN_SCALE, MAX_SCALE),
            opacity = AppPrefs.float(KEY_OPACITY, DEFAULT_OPACITY).coerceIn(MIN_OPACITY, MAX_OPACITY),
        )
    }

    /** Moves the pad's centre in memory while it is dragged. Clamped so the pad stays on screen. Call [save] at the end. */
    fun moveTo(x: Float, y: Float) {
        stateFlow.value = stateFlow.value.copy(
            x = x.coerceIn(MIN_POSITION, MAX_POSITION),
            y = y.coerceIn(MIN_POSITION, MAX_POSITION),
        )
    }

    /** Sets the size multiple in memory. Call [save] to keep it. */
    fun setScale(scale: Float) {
        stateFlow.value = stateFlow.value.copy(scale = scale.coerceIn(MIN_SCALE, MAX_SCALE))
    }

    /** Sets the opacity in memory. Call [save] to keep it. */
    fun setOpacity(opacity: Float) {
        stateFlow.value = stateFlow.value.copy(opacity = opacity.coerceIn(MIN_OPACITY, MAX_OPACITY))
    }

    /** Saves the current state. */
    fun save() {
        val current = stateFlow.value
        AppPrefs.edit { editor ->
            editor.putFloat(KEY_X, current.x)
            editor.putFloat(KEY_Y, current.y)
            editor.putFloat(KEY_SCALE, current.scale)
            editor.putFloat(KEY_OPACITY, current.opacity)
        }
    }

    /** Puts the pad back to its default place, size and opacity, and saves it. */
    fun resetToDefault() {
        stateFlow.value = defaultState
        save()
    }
}

/**
 * The pad's geometry in view pixels. Pure, so it can be tested without a device. The drawing and the touch routing both use
 * these, so the area that is drawn is the area that responds to a touch.
 */
object CursorPadGeometry {

    /** The default diameter, as a fraction of the shorter side of the view, at scale 1. */
    private const val BASE_DIAMETER_FRACTION = 0.14f

    /** The pad's radius in view pixels. */
    fun radiusPx(viewWidth: Int, viewHeight: Int, scale: Float): Float =
        min(viewWidth, viewHeight) * BASE_DIAMETER_FRACTION * scale / 2f

    /** The pad's centre in view pixels. */
    fun centrePx(state: CursorPad.State, viewWidth: Int, viewHeight: Int): Pair<Float, Float> =
        Pair(state.x * viewWidth, state.y * viewHeight)

    /** True if the view point is inside the pad. */
    fun hit(viewX: Float, viewY: Float, state: CursorPad.State, viewWidth: Int, viewHeight: Int): Boolean {
        if (viewWidth <= 0 || viewHeight <= 0) return false
        val (cx, cy) = centrePx(state, viewWidth, viewHeight)
        val radius = radiusPx(viewWidth, viewHeight, state.scale)
        val dx = viewX - cx
        val dy = viewY - cy
        return sqrt(dx * dx + dy * dy) <= radius
    }
}
