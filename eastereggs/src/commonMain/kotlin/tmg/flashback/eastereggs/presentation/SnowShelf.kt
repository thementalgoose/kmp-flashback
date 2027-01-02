package tmg.flashback.eastereggs.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import tmg.flashback.style.AppTheme
import tmg.flashback.style.ApplicationThemePreview
import tmg.flashback.style.preview.PreviewTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tmg.flashback.infrastructure.device.Device

/**
 * Default wave for the top edge of the snow. Each value is a fraction (0..1) of the shelf
 * height, evenly spaced across the width. 0 is the top of the shelf, 1 is the bottom.
 */
val defaultSnowShelfTop: List<Float> = listOf(
    0.45f, 0.30f, 0.50f, 0.35f, 0.37f, 0.30f, 0.45f, 0.35f, 0.35f, 0.40f
)

/** Default wave for the bottom edge of the snow, same format as [defaultSnowShelfTop]. */
val defaultSnowShelfBottom: List<Float> = listOf(
    0.85f, 0.82f, 0.90f, 0.75f, 0.96f, 0.93f, 0.98f, 0.88f, 0.95f, 0.85f
)

private val snowColor = Color.White
private val snowShadeColor = Color(0xFFF4FAFF)
private val shelfHeight = 20.dp
private val shelfVerticalOffset = 7.dp
private val shelfOverhang = 4.dp

/**
 * A layer of snow that sits on top of a component. Renders nothing when disabled.
 *
 * @param top heights of the top edge, as fractions (0..1) of [height]. Linked by smooth curves
 * @param bottom heights of the bottom edge, as fractions (0..1) of [height]. Linked by smooth curves
 */
@Composable
fun SnowShelf(
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    height: Dp = shelfHeight,
    top: List<Float> = defaultSnowShelfTop,
    bottom: List<Float> = defaultSnowShelfBottom,
    color: Color = snowColor,
    shadeColor: Color = snowShadeColor,
) {
    if (!isEnabled || Device.isInstrumented) return
    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        drawSnowShelf(size, top, bottom, color, shadeColor)
    }
}

/**
 * Draws a snow shelf over the top edge of the component, without affecting layout.
 *
 * @param height target height of the snow shelf
 * @param top heights of the top edge, as fractions (0..1) of [height]
 * @param bottom heights of the bottom edge, as fractions (0..1) of [height]
 */
fun Modifier.snowShelf(
    isEnabled: Boolean,
    height: Dp = shelfHeight,
    top: List<Float> = defaultSnowShelfTop,
    bottom: List<Float> = defaultSnowShelfBottom,
    verticalOffset: Dp = shelfVerticalOffset,
    overhang: Dp = shelfOverhang,
    color: Color = snowColor,
    shadeColor: Color = snowShadeColor,
): Modifier {
    if (!isEnabled || Device.isInstrumented) return this
    return this.drawWithContent {
        drawContent()
        val overhangPx = overhang.toPx()
        val shelfSize = Size(size.width + overhangPx * 2, height.toPx())
        translate(left = -overhangPx, top = -verticalOffset.toPx()) {
            drawSnowShelf(shelfSize, top, bottom, color, shadeColor)
        }
    }
}

private fun DrawScope.drawSnowShelf(
    size: Size,
    top: List<Float>,
    bottom: List<Float>,
    color: Color,
    shadeColor: Color,
) {
    val shade = snowShelfPath(size, top, bottom)
    // Highlight layer: sits between the top edge and the bottom edge
    val highlightBottom = top.zip(bottom.ifEmpty { top }) { t, b -> t + (b - t) * 0.45f }
    val highlight = snowShelfPath(size, top, highlightBottom)

    // Soft shadow
    val shadowOffsets = listOf(0.5f to 0.06f, 1.5f to 0.05f, 2.5f to 0.04f)
    shadowOffsets.forEach { (radius, alpha) ->
        translate(top = radius.dp.toPx() * 0.5f) {
            drawPath(shade, Color.Black.copy(alpha = alpha), style = androidx.compose.ui.graphics.drawscope.Stroke(width = radius.dp.toPx() * 2))
        }
    }
    drawPath(shade, shadeColor)
    drawPath(highlight, color)
}

/**
 * Builds a closed path from a top and bottom list of fractions of the height, each linked by
 * smooth curves and evenly spaced across the width.
 */
internal fun snowShelfPath(size: Size, top: List<Float>, bottom: List<Float>): Path {
    val topPoints = top.ifEmpty { listOf(0f) }
    val bottomPoints = bottom.ifEmpty { listOf(1f) }
    return Path().apply {
        val topPts = snowShelfPoints(topPoints, size)
        moveTo(topPts.first().first, topPts.first().second)
        curveThrough(topPts)
        val bottomPts = snowShelfPoints(bottomPoints, size).reversed()
        lineTo(bottomPts.first().first, bottomPts.first().second)
        curveThrough(bottomPts)
        close()
    }
}

internal fun snowShelfPoints(values: List<Float>, size: Size): List<Pair<Float, Float>> {
    if (values.size == 1) {
        val y = values[0].coerceIn(0f, 1f) * size.height
        return listOf(0f to y, size.width to y)
    }
    return values.mapIndexed { index, value ->
        (size.width * index / (values.size - 1)) to (value.coerceIn(0f, 1f) * size.height)
    }
}

private fun Path.curveThrough(points: List<Pair<Float, Float>>) {
    for (i in 1 until points.size) {
        val (x0, y0) = points[i - 1]
        val (x1, y1) = points[i]
        val midX = (x0 + x1) / 2f
        cubicTo(midX, y0, midX, y1, x1, y1)
    }
}

@PreviewTheme
@Composable
private fun PreviewSnowShelfComposable() {
    ApplicationThemePreview {
        Column(modifier = Modifier.padding(16.dp)) {
            SnowShelf()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(AppTheme.colors.surfaceContainer2)
            )
        }
    }
}

@PreviewTheme
@Composable
private fun PreviewSnowShelfModifier() {
    ApplicationThemePreview {
        Box(modifier = Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .snowShelf(isEnabled = true)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppTheme.colors.surfaceContainer2)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewSnowShelfCustomPath() {
    ApplicationThemePreview {
        Box(modifier = Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .snowShelf(
                        isEnabled = true,
                        height = 32.dp,
                        top = listOf(0.45f, 0.4f, 0.5f, 0.4f),
                        bottom = listOf(0.9f, 0.8f, 1.0f, 0.85f),
                    )
                    .background(AppTheme.colors.surfaceContainer2)
            )
        }
    }
}
