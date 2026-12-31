package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.SemesterEntity
import com.example.domain.Formatters
import com.example.ui.GpaUiState
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.EmptyStateCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterManagementScreen(
    state: GpaUiState.Ready,
    onNavigateBack: () -> Unit,
    onSaveSemester: (id: Long, name: String, academicYear: String, displayOrder: Int) -> Unit,
    onDeleteSemester: (SemesterEntity) -> Unit,
    onCountAttemptsInSemester: suspend (Long) -> Int,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var editingSemester by remember { mutableStateOf<SemesterEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Pair<SemesterEntity, Int>?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Quản lý học kỳ", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSemester = null
                    showFormDialog = true
                },
                modifier = Modifier.testTag("fab_add_semester"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm học kỳ")
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.semesters.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "Chưa có học kỳ nào",
                            description = "Tạo học kỳ để bắt đầu quản lý môn học và theo dõi GPA theo từng kỳ.",
                            actionLabel = "Thêm học kỳ",
                            onAction = {
                                editingSemester = null
                                showFormDialog = true
                            },
                        )
                    }
                } else {
                    items(state.summary.semesterSummaries, key = { it.semester.id }) { semSummary ->
                        val sem = semSummary.semester
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = "#${sem.displayOrder}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = sem.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Năm học ${sem.academicYear} • ${semSummary.gradedCourseCount} môn có điểm",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = if (semSummary.hasGradedData) {
                                            "GPA: ${Formatters.formatGpa(semSummary.gpa4)} • Đạt ${semSummary.passedCredits}/${semSummary.gradedCredits} TC"
                                        } else {
                                            "Chưa có điểm tổng kết"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingSemester = sem
                                        showFormDialog = true
                                    },
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Sửa học kỳ")
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            val count = onCountAttemptsInSemester(sem.id)
                                            pendingDelete = sem to count
                                        }
                                    },
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Xóa học kỳ",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        val editing = editingSemester
        var name by remember(editing?.id) { mutableStateOf(editing?.name ?: "") }
        var year by remember(editing?.id) { mutableStateOf(editing?.academicYear ?: "2025–2026") }
        var orderText by remember(editing?.id) {
            mutableStateOf(
                editing?.displayOrder?.toString()
                    ?: ((state.semesters.maxOfOrNull { it.displayOrder } ?: 0) + 1).toString()
            )
        }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = { Text(if (editing == null) "Thêm học kỳ" else "Sửa học kỳ", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; err = null },
                        label = { Text("Tên học kỳ *") },
                        placeholder = { Text("VD: HK1 2025–2026") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Năm học") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = orderText,
                        onValueChange = { orderText = it; err = null },
                        label = { Text("Thứ tự hiển thị") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    if (err != null) {
                        Text(err ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val order = orderText.trim().toIntOrNull()
                        when {
                            name.isBlank() -> err = "Tên học kỳ không được để trống."
                            order == null || order <= 0 -> err = "Thứ tự phải là số nguyên dương."
                            else -> {
                                onSaveSemester(editing?.id ?: 0L, name.trim(), year.trim().ifBlank { "2025–2026" }, order)
                                showFormDialog = false
                            }
                        }
                    }
                ) { Text("Lưu") }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) { Text("Hủy") }
            },
        )
    }

    pendingDelete?.let { (sem, count) ->
        ConfirmDialog(
            title = "Xóa học kỳ \"${sem.name}\"?",
            message = if (count > 0) {
                "Cảnh báo: Học kỳ này đang chứa $count lượt môn học. Khi xóa học kỳ, toàn bộ $count lượt môn học đó cũng sẽ bị xóa theo!"
            } else {
                "Bạn có chắc chắn muốn xóa học kỳ này không?"
            },
            confirmLabel = "Xóa học kỳ",
            isDestructive = true,
            onConfirm = {
                onDeleteSemester(sem)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}
