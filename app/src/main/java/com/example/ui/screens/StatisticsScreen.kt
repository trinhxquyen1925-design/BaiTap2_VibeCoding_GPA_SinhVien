package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LetterGrade
import com.example.domain.CourseImpactItem
import com.example.domain.Formatters
import com.example.ui.GpaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.GradeDistributionBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SemesterCreditsChart
import com.example.ui.components.SemesterGpaChart
import com.example.ui.theme.LocalSemanticColors

@Composable
fun StatisticsScreen(
    state: GpaUiState.Ready,
    onOpenCourseDetail: (Long) -> Unit,
    onNavigateToCourses: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.summary
    val semantic = LocalSemanticColors.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Thống kê kết quả",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Quy tắc tính tích lũy: ${state.retakePolicy.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (!summary.hasGradedData) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Analytics,
                        title = "Chưa có dữ liệu thống kê",
                        description = "Hãy thêm các môn học đã có điểm để xem biểu đồ GPA, phân bố điểm chữ và phân tích môn cần cải thiện.",
                        actionLabel = "Đi tới Môn học",
                        onAction = onNavigateToCourses,
                    )
                }
                return@LazyColumn
            }

            // GPA Trend Chart across Semesters
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Xu hướng GPA qua các học kỳ",
                            subtitle = "Biểu đồ cột kết hợp đường xu hướng (thang 4,0)",
                        )
                        SemesterGpaChart(
                            semesters = summary.semesterSummaries,
                            targetGpa = state.settings.defaultTargetGpa,
                        )
                    }
                }
            }

            // Grade Distribution A, B, C, D, F
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Phân bố điểm chữ (tích lũy)",
                            subtitle = "Theo ${summary.totalAttemptedCredits} tín chỉ đã có điểm",
                        )
                        GradeDistributionBarChart(distribution = summary.gradeDistribution)
                    }
                }
            }

            // Credits per Semester
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Tín chỉ theo từng học kỳ",
                            subtitle = "Đã học, đạt và không đạt (tính cả các lần học trong kỳ)",
                        )
                        SemesterCreditsChart(semesters = summary.semesterSummaries)
                    }
                }
            }

            // Top Drag Courses
            if (summary.topDragCourses.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Môn đang kéo GPA xuống nhiều nhất",
                        subtitle = "Xếp theo mức giảm GPA tích lũy hiện tại",
                    )
                }
                items(summary.topDragCourses, key = { "drag_${it.resolved.course.id}" }) { item ->
                    ImpactCourseRow(
                        item = item,
                        metricValue = "−${Formatters.formatGpa(item.currentGpaDrop)}",
                        metricLabel = "kéo giảm",
                        metricColor = semantic.gradeF,
                        onClick = { onOpenCourseDetail(item.resolved.course.id) },
                    )
                }
            }

            // Retake Recommendations
            if (summary.retakeRecommendations.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Đề xuất học lại / cải thiện",
                        subtitle = "Xếp theo mức GPA tích lũy có thể tăng nếu cải thiện lên A+ (4,0)",
                    )
                }
                items(summary.retakeRecommendations, key = { "retake_${it.resolved.course.id}" }) { item ->
                    val grade = item.resolved.letterGrade
                    val label = if (grade != null && !grade.isPassed) "Ưu tiên học lại" else "Lên A+"
                    val hint = buildList {
                        if (item.gainIfImprovedToB > 0.001) add("B: +${Formatters.formatGpa(item.gainIfImprovedToB)}")
                        if (item.gainIfImprovedToA > 0.001) add("A: +${Formatters.formatGpa(item.gainIfImprovedToA)}")
                    }.joinToString(" • ").ifBlank { null }
                    ImpactCourseRow(
                        item = item,
                        metricValue = "+${Formatters.formatGpa(item.gainIfImprovedToAPlus)}",
                        metricLabel = label,
                        metricColor = semantic.success,
                        extraHint = hint,
                        onClick = { onOpenCourseDetail(item.resolved.course.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ImpactCourseRow(
    item: CourseImpactItem,
    metricValue: String,
    metricLabel: String,
    metricColor: androidx.compose.ui.graphics.Color,
    extraHint: String? = null,
    onClick: () -> Unit,
) {
    val grade = item.resolved.letterGrade
    val scoreText = when {
        grade?.isSpecial == true -> grade.fullName
        item.resolved.effectiveScore10 != null -> "${Formatters.formatScore10(item.resolved.effectiveScore10)}/10"
        else -> "–"
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GradeBadge(grade = grade, size = 44.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.resolved.course.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.resolved.course.courseCode} • ${item.resolved.course.credits} TC • $scoreText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (extraHint != null) {
                    Text(
                        text = extraHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = metricValue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = metricColor,
                )
                Text(
                    text = metricLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
