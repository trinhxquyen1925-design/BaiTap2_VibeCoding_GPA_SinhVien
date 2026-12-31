package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.GradeEntryMode
import com.example.domain.Formatters
import com.example.domain.ResolvedCourseAttempt
import com.example.ui.GpaUiState
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.GradeBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    state: GpaUiState.Ready,
    courseId: Long,
    onNavigateBack: () -> Unit,
    onEditAttempt: (courseId: Long, attemptId: Long) -> Unit,
    onAddRetake: (courseId: Long) -> Unit,
    onDeleteAttempt: (CourseAttemptEntity) -> Unit,
    onDeleteWholeCourse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val course = remember(state.courses, courseId) { state.courses.find { it.id == courseId } }
    val attempts = remember(state.summary.resolvedAttempts, courseId) {
        state.summary.resolvedAttempts
            .filter { it.course.id == courseId }
            .sortedBy { it.attemptWithComponents.attempt.attemptNumber }
    }
    val countedAttempt = attempts.find { it.isCountedInCumulative } ?: attempts.lastOrNull()
    val semantic = LocalSemanticColors.current

    var attemptToDelete by remember { mutableStateOf<CourseAttemptEntity?>(null) }
    var showDeleteCourseDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết môn học", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (course != null) {
                        IconButton(
                            onClick = { showDeleteCourseDialog = true },
                            modifier = Modifier.testTag("delete_course_button"),
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Xóa môn học",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (course == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Không tìm thấy thông tin môn học.")
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Hero summary card
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                GradeBadge(grade = countedAttempt?.letterGrade, size = 60.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = course.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${course.courseCode} • ${course.credits} tín chỉ",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    val countedLetter = countedAttempt?.letterGrade
                                    val score10 = countedAttempt?.effectiveScore10
                                    if (countedLetter?.isSpecial == true) {
                                        Text(
                                            text = "${countedLetter.label} – ${countedLetter.fullName} (tính 0,0 hệ 10 • 0,00 hệ 4, không đạt)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    } else if (score10 != null && countedLetter != null) {
                                        Text(
                                            text = "Điểm tích lũy: ${Formatters.formatScore10(score10)}/10 (${Formatters.formatGpa(countedAttempt.gpa4 ?: 0.0)}/4,0)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    } else {
                                        Text(
                                            text = "Chưa có điểm tổng kết",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            if (attempts.size > 1) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Text(
                                        text = "Môn có ${attempts.size} lần học. Quy tắc hiện tại: ${state.retakePolicy.displayName} — tín chỉ chỉ tính 1 lần vào GPA tích lũy.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    )
                                }
                            }
                            Button(
                                onClick = { onAddRetake(course.id) },
                                modifier = Modifier.fillMaxWidth().testTag("add_retake_button"),
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Thêm lần học lại / cải thiện")
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Lịch sử các lần học (${attempts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                items(attempts, key = { it.attemptWithComponents.attempt.id }) { item ->
                    AttemptHistoryCard(
                        item = item,
                        onEdit = { onEditAttempt(course.id, item.attemptWithComponents.attempt.id) },
                        onDelete = { attemptToDelete = item.attemptWithComponents.attempt },
                        showDelete = attempts.size > 1,
                        successColor = semantic.success,
                    )
                }
            }
        }
    }

    attemptToDelete?.let { attempt ->
        ConfirmDialog(
            title = "Xóa lần học ${attempt.attemptNumber}?",
            message = "Lần học này sẽ bị xóa khỏi lịch sử môn học và GPA sẽ được tính lại ngay lập tức.",
            confirmLabel = "Xóa",
            isDestructive = true,
            onConfirm = {
                onDeleteAttempt(attempt)
                attemptToDelete = null
            },
            onDismiss = { attemptToDelete = null },
        )
    }

    if (showDeleteCourseDialog && course != null) {
        ConfirmDialog(
            title = "Xóa môn \"${course.name}\"?",
            message = "Toàn bộ ${attempts.size} lần học và điểm thành phần của môn này sẽ bị xóa vĩnh viễn.",
            confirmLabel = "Xóa môn",
            isDestructive = true,
            onConfirm = {
                showDeleteCourseDialog = false
                onDeleteWholeCourse()
                onNavigateBack()
            },
            onDismiss = { showDeleteCourseDialog = false },
        )
    }
}

@Composable
private fun AttemptHistoryCard(
    item: ResolvedCourseAttempt,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    showDelete: Boolean,
    successColor: androidx.compose.ui.graphics.Color,
) {
    val attempt = item.attemptWithComponents.attempt
    val components = item.attemptWithComponents.components.sortedBy { it.displayOrder }
    val mode = GradeEntryMode.fromStorage(attempt.gradeEntryMode)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.isCountedInCumulative) 1.5.dp else 1.dp,
            color = if (item.isCountedInCumulative) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    GradeBadge(grade = item.letterGrade, size = 44.dp)
                    Column {
                        Text(
                            text = "Lần ${attempt.attemptNumber} • ${item.semester.name}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = when {
                                item.letterGrade?.isSpecial == true -> "${item.letterGrade.fullName} • Tính như điểm 0"
                                item.effectiveScore10 != null -> "${Formatters.formatScore10(item.effectiveScore10)}/10 • ${mode.displayName}"
                                else -> "Chưa có điểm"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.letterGrade?.isSpecial == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (item.isCountedInCumulative) {
                    StatusPill(
                        text = "Tính tích lũy",
                        containerColor = successColor.copy(alpha = 0.14f),
                        contentColor = successColor,
                    )
                }
            }

            if (attempt.isGraded && item.letterGrade?.isSpecial != true && components.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Bảng điểm thành phần",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    components.forEach { comp ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${comp.componentName} (${Formatters.formatWeightPercent(comp.weightPercent)}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = Formatters.formatScore10(comp.score10),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    val formula = components.joinToString(" + ") {
                        "${Formatters.formatScore10(it.score10)}×${Formatters.formatWeightPercent(it.weightPercent)}%"
                    }
                    Text(
                        text = "= $formula = ${Formatters.formatScore10(item.effectiveScore10 ?: 0.0)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (attempt.note.isNotBlank()) {
                Text(
                    text = "Ghi chú: ${attempt.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chỉnh sửa")
                }
                if (showDelete) {
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xóa lần này", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
