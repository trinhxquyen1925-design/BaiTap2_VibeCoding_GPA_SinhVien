package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.ui.GpaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WarningBannerCard
import com.example.ui.theme.LocalSemanticColors

@Composable
fun OverviewScreen(
    state: GpaUiState.Ready,
    onAddCourse: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenGoalForecast: () -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenCourseDetail: (Long) -> Unit,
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
            // Greeting header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.settings.studentName.isNotBlank()) {
                                "Xin chào, ${state.settings.studentName}"
                            } else {
                                "GPA Sinh Viên"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (state.settings.className.isNotBlank()) {
                                "Lớp ${state.settings.className} • Quy tắc: ${state.retakePolicy.displayName}"
                            } else {
                                "Quy tắc học lại: ${state.retakePolicy.displayName}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (state.sampleCourseCount > 0) {
                        StatusPill(
                            text = "Dữ liệu mẫu",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            // Hero GPA Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(semantic.heroGradientStart, semantic.heroGradientEnd)
                            )
                        )
                        .testTag("hero_gpa_card"),
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.72f,
                            center = Offset(size.width * 0.92f, size.height * 0.1f),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.height * 0.5f,
                            center = Offset(size.width * 0.12f, size.height * 1.05f),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column {
                                Text(
                                    text = "GPA TÍCH LŨY (HỆ 4)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = Formatters.formatGpa(summary.cumulativeGpa4),
                                        style = MaterialTheme.typography.displayLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = " / 4,00",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(bottom = 10.dp),
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = summary.standing.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HeroSubStat(
                                label = "Trung bình hệ 10",
                                value = if (summary.hasGradedData) Formatters.formatScore10(summary.cumulativeAvg10) else "0,00",
                                modifier = Modifier.weight(1f),
                            )
                            val latest = summary.latestSemester
                            val delta = summary.gpaDeltaVsPrevious
                            HeroSubStat(
                                label = latest?.semester?.name ?: "Kỳ gần nhất",
                                value = if (latest != null) Formatters.formatGpa(latest.gpa4) else "–",
                                badgeText = delta?.let { Formatters.formatDelta(it) },
                                isPositive = (delta ?: 0.0) >= 0.0,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Warnings
            if (summary.warnings.isNotEmpty()) {
                item {
                    WarningBannerCard(warnings = summary.warnings)
                }
            }

            // 4 Quick actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Truy cập nhanh")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionButton(
                            label = "Thêm môn",
                            icon = Icons.Rounded.Add,
                            color = MaterialTheme.colorScheme.primary,
                            onClick = onAddCourse,
                            modifier = Modifier.weight(1f).testTag("quick_add_course"),
                        )
                        QuickActionButton(
                            label = "Thống kê",
                            icon = Icons.Rounded.Analytics,
                            color = MaterialTheme.colorScheme.secondary,
                            onClick = onOpenStatistics,
                            modifier = Modifier.weight(1f).testTag("quick_stats"),
                        )
                        QuickActionButton(
                            label = "Mục tiêu",
                            icon = Icons.Rounded.Flag,
                            color = MaterialTheme.colorScheme.tertiary,
                            onClick = onOpenGoalForecast,
                            modifier = Modifier.weight(1f).testTag("quick_goal"),
                        )
                        QuickActionButton(
                            label = "Mô phỏng",
                            icon = Icons.Rounded.Science,
                            color = semantic.warning,
                            onClick = onOpenSimulator,
                            modifier = Modifier.weight(1f).testTag("quick_simulate"),
                        )
                    }
                }
            }

            // Credit summary metrics grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Tổng hợp tín chỉ")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            label = "Đã học (có điểm)",
                            value = "${summary.totalAttemptedCredits} TC",
                            accentColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.School,
                            supportingText = "${summary.totalUniqueCourseCount} môn học",
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            label = "Tín chỉ đạt",
                            value = "${summary.passedCredits} TC",
                            accentColor = semantic.success,
                            icon = Icons.Rounded.CheckCircle,
                            supportingText = if (summary.ungradedCourseCount > 0) "${summary.ungradedCourseCount} môn chưa điểm" else "Cập nhật đủ",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            label = "Tín chỉ không đạt",
                            value = "${summary.failedCredits} TC",
                            accentColor = if (summary.failedCredits > 0) semantic.gradeF else semantic.success,
                            icon = Icons.Rounded.ErrorOutline,
                            supportingText = "${summary.failedCourseCount} môn F/CT/DC",
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            label = "Kỳ gần nhất",
                            value = summary.latestSemester?.let { Formatters.formatGpa(it.gpa4) } ?: "0,00",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            icon = if ((summary.gpaDeltaVsPrevious ?: 0.0) >= 0) {
                                Icons.AutoMirrored.Rounded.TrendingUp
                            } else {
                                Icons.AutoMirrored.Rounded.TrendingDown
                            },
                            supportingText = summary.gpaDeltaVsPrevious?.let {
                                "${Formatters.formatDelta(it)} so với kỳ trước"
                            } ?: "Chưa có kỳ trước",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Graduation Progress Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoGraph,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Tiến độ tốt nghiệp",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = Formatters.formatPercent(summary.graduationProgressPercent),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (summary.graduationProgressPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.secondaryContainer,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Đã đạt: ${summary.passedCredits} / ${summary.totalProgramCredits} TC",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Còn lại: ${summary.remainingProgramCredits} TC",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Empty State or Priority courses preview
            if (!summary.hasGradedData && state.courses.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.School,
                        title = "Chưa có dữ liệu học tập",
                        description = "Hãy thêm học kỳ và môn học đầu tiên hoặc vào mục Cá nhân để nạp dữ liệu mẫu trải nghiệm.",
                        actionLabel = "Thêm môn học",
                        onAction = onAddCourse,
                    )
                }
            } else if (summary.retakeRecommendations.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Môn cần lưu ý cải thiện",
                        subtitle = "Ưu tiên môn F/CT/DC và điểm thấp nhiều tín chỉ",
                    )
                }
                items(summary.retakeRecommendations.take(3), key = { it.resolved.course.id }) { item ->
                    val grade = item.resolved.letterGrade
                    val scoreLabel = when {
                        grade?.isSpecial == true -> grade.fullName
                        item.resolved.effectiveScore10 != null -> "Điểm ${Formatters.formatScore10(item.resolved.effectiveScore10)}"
                        else -> "Chưa có điểm"
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onOpenCourseDetail(item.resolved.course.id) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            GradeBadge(grade = grade)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.resolved.course.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${item.resolved.course.courseCode} • ${item.resolved.course.credits} TC • $scoreLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${Formatters.formatGpa(item.gainIfImprovedToAPlus)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = "nếu đạt A+",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSubStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    isPositive: Boolean = true,
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                if (badgeText != null) {
                    Surface(
                        color = if (isPositive) Color(0xFF34D399).copy(alpha = 0.3f) else Color(0xFFFCA5A5).copy(alpha = 0.32f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}
