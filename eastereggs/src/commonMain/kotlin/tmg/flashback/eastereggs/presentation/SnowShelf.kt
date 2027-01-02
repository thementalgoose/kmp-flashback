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
import kotlin.math.cos
import kotlin.math.sin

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
private val shelfHorizontalPadding = 4.dp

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
 * Draws a snow shelf along the top edge of the component, without affecting layout. The
 * highest point of the snow lines up with the top of the component, so it never draws above it.
 * The ends slump down towards the bottom, and [horizontalPadding] keeps the shelf off the
 * component's rounded corners.
 * When [cornerRadius] is set, the ends of the snow follow the contour of the component's rounded
 * top corners, softly slumping down over them, as if the snow is sat on top of a shelf.
 *
 * @param verticalOffset lifts the whole shelf up by this amount, so it sits above the component
 * @param height target height of the snow shelf
 * @param top heights of the top edge, as fractions (0..1) of [height]
 * @param bottom heights of the bottom edge, as fractions (0..1) of [height]
 */
fun Modifier.snowShelf(
    isEnabled: Boolean,
    height: Dp = shelfHeight,
    top: List<Float> = defaultSnowShelfTop,
    bottom: List<Float> = defaultSnowShelfBottom,
    horizontalPadding: Dp = shelfHorizontalPadding,
    cornerRadius: Dp = 0.dp,
    verticalOffset: Dp = 0.dp,
    color: Color = snowColor,
    shadeColor: Color = snowShadeColor,
): Modifier {
    if (!isEnabled || Device.isInstrumented) return this
    return this.drawWithContent {
        drawContent()
        val paddingPx = horizontalPadding.toPx()
        val shelfSize = Size((size.width - paddingPx * 2).coerceAtLeast(0f), height.toPx())
        val cornerPx = (cornerRadius - horizontalPadding).coerceAtLeast(0.dp).toPx()
        val highestPoint = (top.minOrNull() ?: 0f).coerceIn(0f, 1f) * shelfSize.height
        translate(left = paddingPx, top = -highestPoint - verticalOffset.toPx()) {
            drawSnowShelf(shelfSize, top, bottom, color, shadeColor, cornerPx, highestPoint)
        }
    }
}

private fun DrawScope.drawSnowShelf(
    size: Size,
    top: List<Float>,
    bottom: List<Float>,
    color: Color,
    shadeColor: Color,
    cornerRadius: Float = 0f,
    topInset: Float = 0f,
) {
    val shade = snowShelfPath(size, top, bottom, cornerRadius = cornerRadius, topInset = topInset)
    // Highlight layer: sits between the top edge and the bottom edge
    val highlightBottom = top.zip(bottom.ifEmpty { top }) { t, b -> t + (b - t) * 0.45f }
    val highlight = snowShelfPath(
        size, top, highlightBottom, capDepth = 0.45f, cornerRadius = cornerRadius, topInset = topInset
    )

    // Soft shadow: offset downwards only, so nothing is drawn above the top of the view
    listOf(1f to 0.06f, 2f to 0.05f, 3f to 0.04f).forEach { (offset, alpha) ->
        translate(top = offset.dp.toPx()) {
            drawPath(shade, Color.Black.copy(alpha = alpha))
        }
    }
    drawPath(shade, shadeColor)
    drawPath(highlight, color)
}

/**
 * Builds a closed path from a top and bottom list of fractions of the height, each linked by
 * smooth curves and evenly spaced across the width.
 */
internal fun snowShelfPath(
    size: Size,
    top: List<Float>,
    bottom: List<Float>,
    capDepth: Float = 1f,
    cornerRadius: Float = 0f,
    topInset: Float = 0f,
): Path {
    val topValues = top.ifEmpty { listOf(0f) }
    val bottomValues = bottom.ifEmpty { listOf(1f) }
    if (cornerRadius > 0f) {
        return cornerSnowShelfPath(size, topValues, bottomValues, cornerRadius.coerceAtMost(size.width / 4f), topInset)
    }
    // The ends are rounded caps that slump down towards the bottom of the shelf
    val radius = minOf(size.height * 0.5f, size.width / 8f)
    val capTop = size.height * 0.6f
    // capDepth 1 = the cap reaches the bottom of the shelf, lower values stop part way down
    val capBottom = capTop + (size.height - capTop) * capDepth
    val left = radius
    val right = size.width - radius
    val interiorStart = radius * 2
    val interiorEnd = size.width - radius * 2
    val topPts = listOf(left to capTop) +
        snowShelfPoints(topValues, size, interiorStart, interiorEnd) +
        listOf(right to capTop)
    val bottomPts = (listOf(left to capBottom) +
        snowShelfPoints(bottomValues, size, interiorStart, interiorEnd) +
        listOf(right to capBottom)).reversed()
    val bulge = radius / 3f
    return Path().apply {
        moveTo(left, capTop)
        curveThrough(topPts)
        cubicTo(size.width + bulge, capTop, size.width + bulge, capBottom, right, capBottom)
        curveThrough(bottomPts)
        cubicTo(-bulge, capBottom, -bulge, capTop, left, capTop)
        close()
    }
}

private const val cornerEndAngle = 0.96f // radians, ~55 degrees round the corner
private const val cornerSamples = 8
private const val cornerEndThickness = 0.35f

/**
 * Snow path whose ends follow a rounded corner. The contour of the component's corner starts
 * [topInset] below the shelf's origin. The snow hugs the contour and thins out as it slumps
 * down it, ending in a soft rounded cap.
 */
private fun cornerSnowShelfPath(
    size: Size,
    topValues: List<Float>,
    bottomValues: List<Float>,
    radius: Float,
    topInset: Float,
): Path {
    val topEdge = topValues.first() * size.height
    val bottomEdge = bottomValues.first() * size.height
    val topEdgeEnd = topValues.last() * size.height
    val bottomEdgeEnd = bottomValues.last() * size.height

    // Point on the corner contour at [angle] round from the top, for the left corner. Returns
    // the x, the contour's y, and how thick the snow is (1 at the top, thinning down the corner)
    fun corner(angle: Float, edgeTop: Float, edgeBottom: Float): Triple<Float, Float, Float> {
        val x = radius - radius * sin(angle)
        val contourY = topInset + radius * (1f - cos(angle))
        val thickness = 1f - (1f - cornerEndThickness) * (angle / cornerEndAngle)
        return Triple(x, contourY + (edgeTop - topInset) * thickness, contourY + (edgeBottom - topInset) * thickness)
    }

    val angles = List(cornerSamples + 1) { cornerEndAngle * (cornerSamples - it) / cornerSamples }
    val leftTop = angles.map { corner(it, topEdge, bottomEdge).let { (x, t, _) -> x to t } }
    val leftBottom = angles.map { corner(it, topEdge, bottomEdge).let { (x, _, b) -> x to b } }
    val rightTop = angles.map { corner(it, topEdgeEnd, bottomEdgeEnd).let { (x, t, _) -> size.width - x to t } }.reversed()
    val rightBottom = angles.map { corner(it, topEdgeEnd, bottomEdgeEnd).let { (x, _, b) -> size.width - x to b } }.reversed()

    val interiorTop = snowShelfPoints(topValues, size, radius, size.width - radius)
    val interiorBottom = snowShelfPoints(bottomValues, size, radius, size.width - radius)

    return Path().apply {
        moveTo(leftTop.first().first, leftTop.first().second)
        // Top edge: down the left corner up to the wave, across, and down the right corner
        curveThrough(leftTop + interiorTop.drop(1).dropLast(1) + rightTop)
        // Soft rounded cap on the right end
        val rightEndTop = rightTop.last()
        val rightEndBottom = rightBottom.last()
        val capBulge = (rightEndBottom.second - rightEndTop.second).coerceAtLeast(1f)
        cubicTo(rightEndTop.first + capBulge, rightEndTop.second, rightEndBottom.first + capBulge, rightEndBottom.second, rightEndBottom.first, rightEndBottom.second)
        // Bottom edge back again
        curveThrough(rightBottom.reversed() + interiorBottom.drop(1).dropLast(1).reversed() + leftBottom.reversed())
        val leftEndTop = leftTop.first()
        val leftEndBottom = leftBottom.first()
        cubicTo(leftEndBottom.first - capBulge, leftEndBottom.second, leftEndTop.first - capBulge, leftEndTop.second, leftEndTop.first, leftEndTop.second)
        close()
    }
}

/** Evenly spaced points between [startX] and [endX], scaled to the height of [size]. */
internal fun snowShelfPoints(
    values: List<Float>,
    size: Size,
    startX: Float = 0f,
    endX: Float = size.width,
): List<Pair<Float, Float>> {
    if (values.size == 1) {
        val y = values[0].coerceIn(0f, 1f) * size.height
        return listOf(startX to y, endX to y)
    }
    return values.mapIndexed { index, value ->
        (startX + (endX - startX) * index / (values.size - 1)) to (value.coerceIn(0f, 1f) * size.height)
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
