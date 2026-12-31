package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.domain.GradeDistributionItem
import com.example.domain.SemesterSummary
import com.example.ui.theme.LocalSemanticColors

@Composable
fun SemesterGpaChart(
    semesters: List<SemesterSummary>,
    targetGpa: Double,
    modifier: Modifier = Modifier,
) {
    val graded = semesters.filter { it.hasGradedData }
    if (graded.isEmpty()) {
        Text(
            text = "Chưa có dữ liệu điểm để vẽ biểu đồ GPA.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 16.dp),
        )
        return
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val targetColor = LocalSemanticColors.current.warning

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChartLegendDot(color = primary, label = "GPA học kỳ")
            ChartLegendDot(color = targetColor, label = "Mục tiêu (${Formatters.formatGpa(targetGpa)})")
        }
        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                val topPad = 18.dp.toPx()
                val bottomPad = 10.dp.toPx()
                val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val leftPad = 4.dp.toPx()
                val rightPad = 4.dp.toPx()
                val usableWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)

                // Grid lines at 0, 1, 2, 3, 4
                for (level in 0..4) {
                    val y = topPad + chartHeight * (1f - level / 4f)
                    drawLine(
                        color = outlineVariant,
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                // Target dashed line
                val clampedTarget = targetGpa.coerceIn(0.0, 4.0).toFloat()
                val targetY = topPad + chartHeight * (1f - clampedTarget / 4f)
                drawLine(
                    color = targetColor,
                    start = Offset(leftPad, targetY),
                    end = Offset(size.width - rightPad, targetY),
                    strokeWidth = 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                )

                val slotWidth = usableWidth / graded.size
                val barWidth = (slotWidth * 0.48f).coerceAtMost(44.dp.toPx()).coerceAtLeast(14.dp.toPx())
                val linePoints = mutableListOf<Offset>()

                graded.forEachIndexed { idx, item ->
                    val centerX = leftPad + slotWidth * idx + slotWidth / 2f
                    val ratio = (item.gpa4 / 4.0).toFloat().coerceIn(0f, 1f)
                    val barH = chartHeight * ratio
                    val barTop = topPad + chartHeight - barH

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(secondary, primary),
                            startY = barTop,
                            endY = topPad + chartHeight,
                        ),
                        topLeft = Offset(centerX - barWidth / 2f, barTop),
                        size = Size(barWidth, barH.coerceAtLeast(2.dp.toPx())),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                    linePoints.add(Offset(centerX, barTop))
                }

                // Trend line connecting bar tops
                if (linePoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(linePoints.first().x, linePoints.first().y)
                        for (i in 1 until linePoints.size) {
                            lineTo(linePoints[i].x, linePoints[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = primary.copy(alpha = 0.85f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                linePoints.forEach { pt ->
                    drawCircle(color = Color.White, radius = 5.dp.toPx(), center = pt)
                    drawCircle(color = primary, radius = 3.2.dp.toPx(), center = pt)
                }
            }
        }

        // Value + Semester Labels aligned underneath
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            graded.forEach { item ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = Formatters.formatGpa(item.gpa4),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = item.semester.name.replace("20", "'").replace("–", "-"),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun GradeDistributionBarChart(
    distribution: List<GradeDistributionItem>,
    modifier: Modifier = Modifier,
) {
    val maxCredits = (distribution.maxOfOrNull { it.credits } ?: 1).coerceAtLeast(1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        distribution.forEach { item ->
            val color = gradeColor(item.grade)
            val fraction = (item.credits.toFloat() / maxCredits.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.grade.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        maxLines = 1,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (item.grade.isSpecial) {
                                "${item.grade.fullName}: ${item.courseCount} môn • ${item.credits} TC"
                            } else {
                                "${item.courseCount} môn • ${item.credits} TC"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = Formatters.formatPercent(item.sharePercent),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                    ) {
                        drawRoundRect(
                            color = color.copy(alpha = 0.14f),
                            size = size,
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        if (fraction > 0f) {
                            drawRoundRect(
                                color = color,
                                size = Size(size.width * fraction, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SemesterCreditsChart(
    semesters: List<SemesterSummary>,
    modifier: Modifier = Modifier,
) {
    val items = semesters.filter { it.gradedCredits > 0 || it.ungradedCredits > 0 }
    if (items.isEmpty()) {
        Text(
            text = "Chưa có dữ liệu tín chỉ theo học kỳ.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 12.dp),
        )
        return
    }
    val semantic = LocalSemanticColors.current
    val passedColor = semantic.gradeA
    val failedColor = semantic.gradeF
    val maxCredits = (items.maxOfOrNull { it.gradedCredits } ?: 1).coerceAtLeast(1)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChartLegendDot(color = passedColor, label = "Tín chỉ đạt")
            ChartLegendDot(color = failedColor, label = "Tín chỉ không đạt")
        }
        items.forEach { sem ->
            val passedRatio = sem.passedCredits.toFloat() / maxCredits.toFloat()
            val failedRatio = sem.failedCredits.toFloat() / maxCredits.toFloat()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = sem.semester.name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Đã học ${sem.gradedCredits} | Đạt ${sem.passedCredits} | Nợ ${sem.failedCredits} TC",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                    drawRoundRect(
                        color = semantic.gradeNone.copy(alpha = 0.14f),
                        size = size,
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                    val passedW = size.width * passedRatio.coerceIn(0f, 1f)
                    if (passedW > 0f) {
                        drawRoundRect(
                            color = passedColor,
                            size = Size(passedW, size.height),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                    }
                    val failedW = size.width * failedRatio.coerceIn(0f, (1f - passedRatio).coerceAtLeast(0f))
                    if (failedW > 0f) {
                        drawRoundRect(
                            color = failedColor,
                            topLeft = Offset(passedW, 0f),
                            size = Size(failedW, size.height),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
