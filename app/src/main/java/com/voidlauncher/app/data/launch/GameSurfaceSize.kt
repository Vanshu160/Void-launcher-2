package com.voidlauncher.app.data.launch

/**
 * The size of the buffer Minecraft renders into, which is the window size GLFW reports, for a game view of a given size
 * and a resolution scale. The buffer keeps the view's aspect ratio, so the TextureView stretches it without distortion.
 *
 * Touch coordinates arrive in view pixels. [GameInput] converts them with the ratio between the buffer and the view,
 * so a cursor on screen lands on the same place in the game at any scale.
 *
 * No Android dependency, so it can be unit tested on the JVM.
 */
object GameSurfaceSize {

    /** The scale range the setting allows. */
    const val MIN_SCALE = 0.5f
    const val MAX_SCALE = 1f

    /** Returns (width, height) of the render buffer. Both are at least 2 pixels. */
    fun bufferFor(viewWidth: Int, viewHeight: Int, scale: Float): Pair<Int, Int> {
        val s = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        val width = (viewWidth * s).toInt().coerceAtLeast(2)
        val height = (viewHeight * s).toInt().coerceAtLeast(2)
        return width to height
    }
}
