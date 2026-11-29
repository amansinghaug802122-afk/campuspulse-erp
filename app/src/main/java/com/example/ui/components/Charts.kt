package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.VioletSecondary

data class ChartSlice(
    val label: String,
    val value: Float,
    val color: Color,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeDistributionDonutCard(
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Campus Grade Distribution", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Weighted performance across active subjects",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
                Surface(shape = CircleShape, color = IndigoContainer) {
                    Text(
                        "Term 1",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndigoPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(144.dp)) {
                    val strokeWidth = size.minDimension * 0.22f
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    var startAngle = -90f
                    slices.forEach { slice ->
                        val sweep = (slice.value / total) * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                            startAngle += sweep
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${total.toInt()}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text("Grades", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                slices.forEach { slice ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(slice.color))
                        Text(
                            "${slice.label} (${slice.value.toInt()})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectScoreBarCard(
    bars: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Subject Score Breakdown", style = MaterialTheme.typography.titleMedium)
                    Text("Weighted performance across subjects", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                Surface(shape = CircleShape, color = IndigoContainer) {
                    Text("Term 1", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (bars.isEmpty()) {
                Text("No graded subjects yet.", style = MaterialTheme.typography.bodyMedium, color = Slate500)
            } else {
                Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                    val count = bars.size
                    val slotW = size.width / count
                    val barW = (slotW * 0.48f).coerceAtMost(44.dp.toPx())
                    // Guide lines
                    listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                        val y = size.height * (1f - frac)
                        drawLine(Slate200, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    }
                    bars.forEachIndexed { idx, (_, score) ->
                        val h = ((score / 100f).coerceIn(0.05f, 1f)) * size.height
                        val x = idx * slotW + (slotW - barW) / 2f
                        drawRoundRect(
                            color = IndigoPrimary,
                            topLeft = Offset(x, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    bars.forEach { (code, score) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(code, style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text("${score.toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceTrendCard(
    subtitle: String,
    points: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Monthly Attendance Trends", style = MaterialTheme.typography.titleMedium)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                Surface(shape = CircleShape, color = EmeraldContainer) {
                    Text(
                        "+2.4% vs last mo",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                if (points.size < 2) return@Canvas
                val minVal = 60f
                val maxVal = 100f
                val padX = 12.dp.toPx()
                val usableW = size.width - padX * 2
                val stepX = usableW / (points.size - 1)

                // Horizontal grid lines
                listOf(60f, 75f, 90f, 100f).forEach { v ->
                    val y = size.height * (1f - (v - minVal) / (maxVal - minVal))
                    drawLine(Slate200, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                }

                val coords = points.mapIndexed { idx, (_, value) ->
                    val x = padX + idx * stepX
                    val y = size.height * (1f - ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f))
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.size - 1) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, size.height)
                    lineTo(coords.first().x, size.height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(IndigoPrimary.copy(alpha = 0.22f), IndigoPrimary.copy(alpha = 0.01f)),
                    ),
                )
                drawPath(
                    path = linePath,
                    color = IndigoPrimary,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                coords.forEach { pt ->
                    drawCircle(color = IndigoPrimary, radius = 5.dp.toPx(), center = pt)
                    drawCircle(color = Color.White, radius = 2.8.dp.toPx(), center = pt)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEach { (month, value) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(month, style = MaterialTheme.typography.labelSmall, color = Slate500)
                        Text("${value.toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

fun defaultGradeColors() = listOf(EmeraldAccent, IndigoPrimary, VioletSecondary, AmberAccent)
