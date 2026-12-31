package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SimulatedCourseEntity
import com.example.domain.Formatters
import com.example.domain.TargetForecastStatus
import com.example.ui.GpaUiState
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.roundToInt

@Composable
fun GoalsSimulatorScreen(
    state: GpaUiState.Ready,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onUpdateGoalInputs: (targetGpa: Double, plannedCredits: Int) -> Unit,
    onAddSimulatedCourse: (name: String, code: String, credits: Int, expectedScore10: Double, note: String) -> Unit,
    onUpdateSimulatedCourse: (SimulatedCourseEntity) -> Unit,
    onDeleteSimulatedCourse: (SimulatedCourseEntity) -> Unit,
    onConvertSimulatedToReal: (SimulatedCourseEntity, semesterId: Long, saveAsGraded: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabLabels = listOf("Dự báo mục tiêu", "Mô phỏng kỳ tới")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Mục tiêu & Mô phỏng",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        tabLabels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { onSelectTab(idx) },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabLabels.size),
                                modifier = Modifier.testTag("goals_tab_$idx"),
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    TargetForecastContent(
                        state = state,
                        onUpdateGoalInputs = onUpdateGoalInputs,
                    )
                }
            } else {
                item {
                    SimulatorHeaderCard(
                        state = state,
                        onAddSimulatedCourse = onAddSimulatedCourse,
                    )
                }
                if (state.simulatedCourses.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Science,
                            title = "Chưa có môn mô phỏng",
                            description = "Thêm các môn dự kiến học kỳ tới để xem GPA học kỳ và GPA tích lũy dự kiến thay đổi ra sao.",
                        )
                    }
                } else {
                    items(state.simulatedCourses, key = { it.id }) { sim ->
                        SimulatedCourseCard(
                            sim = sim,
                            state = state,
                            onUpdate = onUpdateSimulatedCourse,
                            onDelete = onDeleteSimulatedCourse,
                            onConvert = onConvertSimulatedToReal,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetForecastContent(
    state: GpaUiState.Ready,
    onUpdateGoalInputs: (targetGpa: Double, plannedCredits: Int) -> Unit,
) {
    var targetText by remember(state.settings.defaultTargetGpa) {
        mutableStateOf(Formatters.formatGpa(state.settings.defaultTargetGpa))
    }
    var creditsText by remember(state.settings.plannedNextCredits) {
        mutableStateOf(state.settings.plannedNextCredits.toString())
    }
    var inputErr by remember { mutableStateOf<String?>(null) }

    val forecast = state.targetForecast
    val semantic = LocalSemanticColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Input card
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Đặt mục tiêu GPA tích lũy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                // Preset chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(2.50 to "Khá (2,5)", 3.20 to "Giỏi (3,2)", 3.60 to "Xuất sắc (3,6)").forEach { (preset, label) ->
                        FilterChip(
                            selected = kotlin.math.abs(state.settings.defaultTargetGpa - preset) < 0.01,
                            onClick = {
                                targetText = Formatters.formatGpa(preset)
                                inputErr = null
                                onUpdateGoalInputs(preset, state.settings.plannedNextCredits)
                            },
                            label = { Text(label) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { raw ->
                            targetText = raw
                            val parsed = Formatters.parseDecimalInput(raw)
                            if (parsed == null || parsed < 0.0 || parsed > 4.0) {
                                inputErr = "GPA mục tiêu phải từ 0,00 đến 4,00."
                            } else {
                                inputErr = null
                                onUpdateGoalInputs(parsed, state.settings.plannedNextCredits)
                            }
                        },
                        label = { Text("GPA mục tiêu (0–4)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("target_gpa_input"),
                    )
                    OutlinedTextField(
                        value = creditsText,
                        onValueChange = { raw ->
                            creditsText = raw
                            val parsed = raw.trim().toIntOrNull()
                            if (parsed == null || parsed <= 0) {
                                inputErr = "Số tín chỉ dự kiến phải lớn hơn 0."
                            } else {
                                inputErr = null
                                onUpdateGoalInputs(state.settings.defaultTargetGpa, parsed)
                            }
                        },
                        label = { Text("TC kỳ tới") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("planned_credits_input"),
                    )
                }

                if (inputErr != null) {
                    Text(
                        text = inputErr ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        // Result card
        val (containerColor, contentColor, icon) = when (forecast.status) {
            TargetForecastStatus.ALREADY_ACHIEVED -> Triple(
                semantic.success.copy(alpha = 0.14f),
                semantic.success,
                Icons.Rounded.CheckCircle,
            )
            TargetForecastStatus.IMPOSSIBLE_IN_ONE_SEMESTER, TargetForecastStatus.INVALID_INPUT -> Triple(
                MaterialTheme.colorScheme.errorContainer,
                MaterialTheme.colorScheme.onErrorContainer,
                Icons.Rounded.ErrorOutline,
            )
            else -> Triple(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer,
                Icons.Rounded.Flag,
            )
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = containerColor,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(icon, contentDescription = null, tint = contentColor)
                    Text(
                        text = forecast.headline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = contentColor,
                    )
                }
                Text(
                    text = forecast.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Formula breakdown with real user numbers
        if (forecast.formulaBreakdown.isNotBlank()) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Công thức tính bằng số liệu của bạn",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = forecast.formulaBreakdown,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Hiện tại: ${Formatters.formatGpa(state.summary.cumulativeGpa4)} × ${state.summary.totalAttemptedCredits} TC = ${Formatters.formatGpa(state.summary.cumulativeQualityPoints)} điểm quy đổi.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulatorHeaderCard(
    state: GpaUiState.Ready,
    onAddSimulatedCourse: (name: String, code: String, credits: Int, expectedScore10: Double, note: String) -> Unit,
) {
    val sim = state.simulationResult
    val semantic = LocalSemanticColors.current
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Kết quả mô phỏng",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    StatusPill(
                        text = "Chưa tính vào GPA thật",
                        containerColor = semantic.warningContainer,
                        contentColor = semantic.onWarningContainer,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GPA kỳ dự kiến", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (sim.hasSimulatedCourses) Formatters.formatGpa(sim.simulatedSemesterGpa4) else "0,00",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text("${sim.totalSimulatedCredits} TC dự kiến", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GPA tích lũy dự kiến", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = Formatters.formatGpa(sim.projectedCumulativeGpa4),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${Formatters.formatDelta(sim.cumulativeGpaDelta)} • ${sim.projectedCumulativeStanding.shortLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (sim.cumulativeGpaDelta >= 0) semantic.success else semantic.gradeF,
                        )
                    }
                }
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("add_simulated_course_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Thêm môn dự kiến")
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var creditsText by remember { mutableStateOf("3") }
        var scoreText by remember { mutableStateOf("8,0") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Thêm môn mô phỏng", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; err = null },
                        label = { Text("Tên môn dự kiến *") },
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            label = { Text("Mã môn") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = creditsText,
                            onValueChange = { creditsText = it; err = null },
                            label = { Text("TC *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.7f),
                        )
                    }
                    val previewSimScore = Formatters.parseDecimalInput(scoreText)
                        ?.takeIf { it in 0.0..10.0 }
                        ?.let { com.example.domain.GpaCalculator.roundTo1Decimal(it) }
                    val previewSimLetter = previewSimScore?.let { state.gradeScale.score10ToLetterGrade(it) }
                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { scoreText = it; err = null },
                        label = { Text("Điểm hệ 10 kỳ vọng (0–10)") },
                        supportingText = {
                            Text(
                                if (previewSimScore != null && previewSimLetter != null) {
                                    "Quy đổi TNUT: ${Formatters.formatScore10(previewSimScore)} → ${previewSimLetter.label} (${Formatters.formatGpa(previewSimLetter.defaultGpa4)})"
                                } else {
                                    "Làm tròn 1 chữ số thập phân trước khi quy đổi."
                                }
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    if (err != null) {
                        Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val credits = creditsText.trim().toIntOrNull()
                        val score = Formatters.parseDecimalInput(scoreText)
                        when {
                            name.isBlank() -> err = "Tên môn không được để trống."
                            credits == null || credits <= 0 -> err = "Số tín chỉ phải lớn hơn 0."
                            score == null || score !in 0.0..10.0 -> err = "Điểm kỳ vọng phải từ 0 đến 10."
                            else -> {
                                onAddSimulatedCourse(name.trim(), code.trim(), credits, score, "")
                                showAddDialog = false
                            }
                        }
                    }
                ) { Text("Thêm") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Hủy") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimulatedCourseCard(
    sim: SimulatedCourseEntity,
    state: GpaUiState.Ready,
    onUpdate: (SimulatedCourseEntity) -> Unit,
    onDelete: (SimulatedCourseEntity) -> Unit,
    onConvert: (SimulatedCourseEntity, Long, Boolean) -> Unit,
) {
    var sliderScore by remember(sim.id, sim.expectedScore10) {
        mutableFloatStateOf(sim.expectedScore10.toFloat().coerceIn(0f, 10f))
    }
    var showConvertDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val letter = state.gradeScale.score10ToLetterGrade(sliderScore.toDouble())

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GradeBadge(grade = letter, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sim.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${sim.credits} TC • Kỳ vọng ${Formatters.formatScore10(sliderScore.toDouble())}/10 → ${letter.label} (${Formatters.formatGpa(letter.defaultGpa4)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Xóa môn mô phỏng",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Slider(
                value = sliderScore,
                onValueChange = { raw ->
                    val stepped = (raw * 10f).roundToInt() / 10f
                    sliderScore = stepped
                },
                onValueChangeFinished = {
                    onUpdate(sim.copy(expectedScore10 = sliderScore.toDouble()))
                },
                valueRange = 0f..10f,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = { showConvertDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.MoveToInbox, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Chuyển thành môn học thật")
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "Xóa môn mô phỏng?",
            message = "Xóa \"${sim.name}\" khỏi danh sách mô phỏng học kỳ tới.",
            confirmLabel = "Xóa",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                onDelete(sim)
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }

    if (showConvertDialog) {
        var selectedSemesterId by remember {
            mutableStateOf(state.semesters.lastOrNull()?.id ?: -1L)
        }
        var expanded by remember { mutableStateOf(false) }
        var saveAsGraded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showConvertDialog = false },
            title = { Text("Chuyển thành môn học thật", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.semesters.isEmpty()) {
                        Text(
                            "Bạn cần tạo ít nhất một học kỳ trong mục Môn học → Học kỳ trước khi chuyển.",
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        val semName = state.semesters.find { it.id == selectedSemesterId }?.name ?: "Chọn học kỳ"
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                        ) {
                            OutlinedTextField(
                                value = semName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Chọn học kỳ đích") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                            ) {
                                state.semesters.forEach { sem ->
                                    DropdownMenuItem(
                                        text = { Text(sem.name) },
                                        onClick = {
                                            selectedSemesterId = sem.id
                                            expanded = false
                                        },
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Lưu luôn điểm kỳ vọng (${Formatters.formatScore10(sim.expectedScore10)})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(checked = saveAsGraded, onCheckedChange = { saveAsGraded = it })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = state.semesters.isNotEmpty() && selectedSemesterId > 0L,
                    onClick = {
                        onConvert(sim, selectedSemesterId, saveAsGraded)
                        showConvertDialog = false
                    },
                ) { Text("Chuyển") }
            },
            dismissButton = {
                TextButton(onClick = { showConvertDialog = false }) { Text("Hủy") }
            },
        )
    }
}
