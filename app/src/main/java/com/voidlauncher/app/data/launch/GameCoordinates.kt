package com.voidlauncher.app.data.launch

/**
 * The one mapping between the two pixel spaces on the game screen.
 *
 * - View pixels: the size of the TextureView. Touch events and the Compose overlays (the cursor arrow and the cursor pad)
 *   use these.
 * - Window pixels: the size GLFW reports for the game window. On Android that is the render buffer, and the native side
 *   reports the framebuffer as the same size. Minecraft and GLFW's cursor use these.
 *
 * The TextureView stretches the render buffer over the whole view, so a point sits at the same fraction of each space.
 * Every conversion between the two goes through this class, and nothing else scales coordinates. It uses no Android
 * types, so it is unit tested.
 */
class GameCoordinates {

    var viewWidth = 0
        private set
    var viewHeight = 0
        private set
    var windowWidth = 0
        private set
    var windowHeight = 0
        private set

    fun setView(width: Int, height: Int) {
        viewWidth = width
        viewHeight = height
    }

    fun setWindow(width: Int, height: Int) {
        windowWidth = width
        windowHeight = height
    }

    /** Converts a view x coordinate to window pixels. Returns x unchanged until both sizes are known. */
    fun viewToWindowX(x: Float): Float = if (viewWidth > 0 && windowWidth > 0) x * windowWidth / viewWidth else x

    /** Converts a view y coordinate to window pixels. Returns y unchanged until both sizes are known. */
    fun viewToWindowY(y: Float): Float = if (viewHeight > 0 && windowHeight > 0) y * windowHeight / viewHeight else y

    /** Converts a window x coordinate to view pixels. Returns x unchanged until both sizes are known. */
    fun windowToViewX(x: Double): Double = if (viewWidth > 0 && windowWidth > 0) x * viewWidth / windowWidth else x

    /** Converts a window y coordinate to view pixels. Returns y unchanged until both sizes are known. */
    fun windowToViewY(y: Double): Double = if (viewHeight > 0 && windowHeight > 0) y * viewHeight / windowHeight else y

    /** Converts a distance measured in view pixels to window pixels, for relative movement. */
    fun viewDeltaToWindowX(dx: Float): Float = if (viewWidth > 0 && windowWidth > 0) dx * windowWidth / viewWidth else dx

    /** Converts a distance measured in view pixels to window pixels, for relative movement. */
    fun viewDeltaToWindowY(dy: Float): Float = if (viewHeight > 0 && windowHeight > 0) dy * windowHeight / viewHeight else dy
}
