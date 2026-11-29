package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.Slate900

@Composable
fun QrCodeCanvas(
    seed: String,
    sizeDp: Dp = 108.dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Slate900),
    ) {
        Canvas(modifier = Modifier.padding(10.dp).size(sizeDp)) {
            val grid = 11
            val cell = this.size.minDimension / grid

            fun drawFinder(ox: Int, oy: Int) {
                drawRect(Slate900, Offset(ox * cell, oy * cell), Size(3 * cell, 3 * cell))
                drawRect(Color.White, Offset((ox + 0.5f) * cell, (oy + 0.5f) * cell), Size(2 * cell, 2 * cell))
                drawRect(Slate900, Offset((ox + 1f) * cell, (oy + 1f) * cell), Size(cell, cell))
            }

            drawFinder(0, 0)
            drawFinder(grid - 3, 0)
            drawFinder(0, grid - 3)

            val hash = seed.hashCode()
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inTopLeft = r < 4 && c < 4
                    val inTopRight = r < 4 && c >= grid - 4
                    val inBottomLeft = r >= grid - 4 && c < 4
                    if (inTopLeft || inTopRight || inBottomLeft) continue

                    val bit = ((hash ushr ((r * grid + c) % 31)) xor (r * 7 + c * 13)) and 1
                    if (bit == 1) {
                        val color = if ((r + c) % 3 == 0) IndigoPrimary else Slate900
                        drawRect(color, Offset(c * cell + 0.5f, r * cell + 0.5f), Size(cell - 1f, cell - 1f))
                    }
                }
            }
        }
    }
}
