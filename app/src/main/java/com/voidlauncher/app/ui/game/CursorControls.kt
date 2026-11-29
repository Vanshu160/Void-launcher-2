package com.voidlauncher.app.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.voidlauncher.app.data.launch.CursorButton
import com.voidlauncher.app.data.launch.GameInput
import com.voidlauncher.app.data.launch.VirtualCursor
import kotlin.math.roundToInt

/**
 * The arrow drawn where the cursor is. It shows only in Minecraft's menus and only while the cursor is on. It takes no
 * touches itself, so a finger on it still reaches the game as a cursor move or a click.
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

/**
 * The Cursor button, which turns the cursor on and off, and the Click button, which clicks where the cursor is. The
 * Click button shows only in menus while the cursor is on. Holding it holds the left button, so an item can be dragged.
 */
@Composable
fun BoxScope.CursorControls() {
    val visible by VirtualCursor.visible.collectAsState()
    Row(
        modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = { VirtualCursor.toggle() }) {
            Text(if (visible) "Cursor on" else "Cursor off", color = Color.White)
        }
    }
    CursorClickLayer()
}

/**
 * The Click button at its saved place. It shows only in menus while the cursor is on. The layer covers the screen but
 * takes no touches, so a finger outside the button still reaches the game.
 */
@Composable
private fun BoxScope.CursorClickLayer() {
    val inWorld by GameInput.inWorld.collectAsState()
    val visible by VirtualCursor.visible.collectAsState()
    val spot by CursorButton.spot.collectAsState()
    if (inWorld || !visible) return

    var area by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val half = with(density) { 28.dp.toPx() }
    Box(modifier = Modifier.matchParentSize().onSizeChanged { area = it }) {
        if (area.width > 0 && area.height > 0) {
            Box(
                modifier = Modifier.offset {
                    IntOffset(
                        (spot.x * area.width - half).roundToInt(),
                        (spot.y * area.height - half).roundToInt(),
                    )
                },
            ) {
                ClickButton()
            }
        }
    }
}

/** A round button that presses the left button for as long as it is held. */
@Composable
private fun ClickButton() {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color(0xB3000000))
            .border(2.dp, Color.White, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        GameInput.setClickHeld(true)
                        tryAwaitRelease()
                        GameInput.setClickHeld(false)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text("Click", color = Color.White, style = MaterialTheme.typography.labelLarge)
    }
}
