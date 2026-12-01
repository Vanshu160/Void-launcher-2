package com.voidlauncher.app.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.voidlauncher.app.data.launch.GameInput
import com.voidlauncher.app.data.launch.VirtualCursor

/**
 * The arrow drawn where the cursor is. It shows only in Minecraft's menus and only while the cursor is on. It takes no
 * touches itself: the position is in view pixels, the same space the touches arrive in, so the arrow sits under the finger.
 */
@Composable
fun VirtualCursorOverlay() {
    val inWorld by GameInput.inWorld.collectAsState()
    val visible by VirtualCursor.visible.collectAsState()
    val position by VirtualCursor.position.collectAsState()
    if (inWorld || !visible) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val u = 1.5f.dp.toPx()
        val arrow = Path().apply {
            moveTo(0f, 0f)
            lineTo(0f, 14f * u)
            lineTo(4f * u, 10.5f * u)
            lineTo(7f * u, 17f * u)
            lineTo(9.5f * u, 16f * u)
            lineTo(6.5f * u, 9.5f * u)
            lineTo(11f * u, 9.5f * u)
            close()
        }
        translate(position.x, position.y) {
            drawPath(arrow, color = Color.White)
            drawPath(arrow, color = Color.Black, style = Stroke(width = 1.dp.toPx()))
        }
    }
}

/** The Cursor on/off button. Turning the cursor off makes a tap move the cursor to the finger and click there. */
@Composable
fun CursorToggle() {
    val visible by VirtualCursor.visible.collectAsState()
    TextButton(onClick = { VirtualCursor.toggle() }) {
        Text(if (visible) "Cursor on" else "Cursor off", color = Color.White)
    }
}
