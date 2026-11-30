package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import kotlin.math.cos
import kotlin.math.sin

private val GoogleMapsBlue = Color(0xFF4285F4)
private val TrueNorthCrimson = Color(0xFFEA4335)

/**
 * Static, true-north-referenced direction diagram for the sensor-free Qibla Finder.
 *
 * Shows fixed N / E / S / W cardinal markers relative to True North (top = 0°) and a
 * crisp directional arrow pointing at the calculated great-circle Qibla bearing.
 * Does NOT rotate with phone sensors and never simulates a live magnetic compass.
 */
@Composable
fun QiblaStaticDirectionDiagram(
    bearingDegrees: Double,
    cardinalSector: String,
    accessibilityDescription: String,
    modifier: Modifier = Modifier
) {
    val safeBearing = if (bearingDegrees.isFinite()) {
        ((bearingDegrees % 360.0) + 360.0) % 360.0
    } else {
        0.0
    }

    val ringColor = Feature3DGoldBorder.copy(alpha = 0.55f)
    val minorTickColor = Color.White.copy(alpha = 0.28f)
    val majorTickColor = Feature3DGoldAccent.copy(alpha = 0.78f)
    val crosshairColor = Color.White.copy(alpha = 0.12f)
    val arrowPrimary = Feature3DGoldAccent
    val dialSurfaceDark = Feature3DEmeraldBase
    val dialSurfaceInner = Color(0xFF0C3527)

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = accessibilityDescription }
            .testTag("qibla_static_direction_diagram")
    ) {
        val diagramSize = maxWidth.coerceAtMost(290.dp)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .widthIn(max = diagramSize)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(dialSurfaceInner, dialSurfaceDark)
                    )
                )
                .border(2.dp, Feature3DGoldBorder.copy(alpha = 0.72f), CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = (size.minDimension / 2f) - 10.dp.toPx()
                val innerRadius = outerRadius * 0.68f
                val arrowRadius = outerRadius * 0.76f

                // Concentric map-grid style rings
                drawCircle(
                    color = ringColor,
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.35f),
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.22f),
                    radius = outerRadius * 0.36f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Subtle N-S and E-W reference crosshairs
                drawLine(
                    color = crosshairColor,
                    start = Offset(center.x, center.y - innerRadius),
                    end = Offset(center.x, center.y + innerRadius),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = crosshairColor,
                    start = Offset(center.x - innerRadius, center.y),
                    end = Offset(center.x + innerRadius, center.y),
                    strokeWidth = 1.dp.toPx()
                )

                // Degree tick marks every 15 degrees (static relative to true north)
                for (deg in 0 until 360 step 15) {
                    val isCardinal = deg % 90 == 0
                    val isIntercardinal = deg % 45 == 0 && !isCardinal
                    val tickLen = when {
                        isCardinal -> 10.dp.toPx()
                        isIntercardinal -> 7.dp.toPx()
                        else -> 4.dp.toPx()
                    }
                    val rad = Math.toRadians(deg - 90.0)
                    val startX = center.x + (outerRadius - tickLen) * cos(rad).toFloat()
                    val startY = center.y + (outerRadius - tickLen) * sin(rad).toFloat()
                    val endX = center.x + outerRadius * cos(rad).toFloat()
                    val endY = center.y + outerRadius * sin(rad).toFloat()
                    drawLine(
                        color = when {
                            deg == 0 -> TrueNorthCrimson
                            isCardinal || isIntercardinal -> majorTickColor
                            else -> minorTickColor
                        },
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = if (isCardinal) 2.2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // True-north subtle top pointer triangle at 0°
                val northTri = Path().apply {
                    val tipY = center.y - outerRadius + 1.dp.toPx()
                    moveTo(center.x, tipY)
                    lineTo(center.x - 5.dp.toPx(), tipY + 9.dp.toPx())
                    lineTo(center.x + 5.dp.toPx(), tipY + 9.dp.toPx())
                    close()
                }
                drawPath(path = northTri, color = TrueNorthCrimson)

                // Arc sweeping clockwise from True North (0°) to the Qibla bearing
                val arcRadius = outerRadius * 0.44f
                drawArc(
                    color = arrowPrimary.copy(alpha = 0.28f),
                    startAngle = -90f,
                    sweepAngle = safeBearing.toFloat(),
                    useCenter = false,
                    topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                    size = Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Static Qibla directional arrow rotated to exact bearing relative to True North
                rotate(degrees = safeBearing.toFloat(), pivot = center) {
                    val shaftEndY = center.y - arrowRadius + 16.dp.toPx()

                    // Soft glow halo along Qibla shaft
                    drawLine(
                        color = arrowPrimary.copy(alpha = 0.26f),
                        start = center,
                        end = Offset(center.x, shaftEndY),
                        strokeWidth = 9.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Crisp main Qibla vector shaft
                    drawLine(
                        color = arrowPrimary,
                        start = center,
                        end = Offset(center.x, shaftEndY),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Sharp directional arrowhead pointing toward Kaaba bearing
                    val headTipY = center.y - arrowRadius
                    val headBaseY = headTipY + 20.dp.toPx()
                    val headHalfW = 10.dp.toPx()
                    val arrowHead = Path().apply {
                        moveTo(center.x, headTipY)
                        lineTo(center.x - headHalfW, headBaseY)
                        lineTo(center.x, headBaseY - 4.dp.toPx())
                        lineTo(center.x + headHalfW, headBaseY)
                        close()
                    }
                    drawPath(path = arrowHead, color = arrowPrimary)

                    // Small Kaaba square emblem anchored near the shaft
                    val kaabaSize = 14.dp.toPx()
                    val kaabaTopLeft = Offset(
                        center.x - kaabaSize / 2f,
                        headBaseY + 6.dp.toPx()
                    )
                    drawRect(
                        color = Color(0xFF141414),
                        topLeft = kaabaTopLeft,
                        size = Size(kaabaSize, kaabaSize)
                    )
                    drawRect(
                        color = arrowPrimary,
                        topLeft = Offset(kaabaTopLeft.x, kaabaTopLeft.y + 3.dp.toPx()),
                        size = Size(kaabaSize, 2.5.dp.toPx())
                    )
                    drawRect(
                        color = arrowPrimary,
                        topLeft = kaabaTopLeft,
                        size = Size(kaabaSize, kaabaSize),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                // Google Maps-inspired user location dot at center
                drawCircle(
                    color = GoogleMapsBlue.copy(alpha = 0.28f),
                    radius = 12.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = Color.White,
                    radius = 7.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = GoogleMapsBlue,
                    radius = 5.dp.toPx(),
                    center = center
                )
            }

            // Fixed cardinal labels: N, E, S, W (always true-north referenced)
            Text(
                text = "N",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                color = TrueNorthCrimson,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
                    .testTag("qibla_cardinal_n")
            )
            Text(
                text = "S",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .testTag("qibla_cardinal_s")
            )
            Text(
                text = "E",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 18.dp)
                    .testTag("qibla_cardinal_e")
            )
            Text(
                text = "W",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 18.dp)
                    .testTag("qibla_cardinal_w")
            )

            // Subtle sector pill inside lower dial area
            Text(
                text = cardinalSector,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Feature3DGoldAccent,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 42.dp)
            )
        }
    }
}
