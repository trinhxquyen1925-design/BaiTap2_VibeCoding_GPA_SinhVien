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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.ComponentInput
import com.example.data.model.GradeEntryMode
import com.example.data.model.LetterGrade
import com.example.domain.Formatters
import com.example.domain.GpaCalculator
import com.example.ui.GpaUiState
import com.example.ui.components.GradeBadge
import com.example.ui.theme.LocalSemanticColors

private data class EditableComponentRow(
    val id: Int,
    val name: String,
    val weightText: String,
    val scoreText: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseFormScreen(
    state: GpaUiState.Ready,
    courseIdArg: Long,
    attemptIdArg: Long,
    preselectedSemesterId: Long,
    isRetake: Boolean,
    onNavigateBack: () -> Unit,
    onSave: (
        existingCourseId: Long?,
        existingAttemptId: Long?,
        courseCode: String,
        courseName: String,
        credits: Int,
        semesterId: Long,
        isGraded: Boolean,
        gradeEntryMode: GradeEntryMode,
        directScore10: Double?,
        specialGrade: String?,
        components: List<ComponentInput>,
        note: String,
        isRetake: Boolean,
    ) -> Unit,
    onQuickAddSemester: (name: String, year: String, order: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val existingCourse = remember(state.courses, courseIdArg) {
        if (courseIdArg > 0L) state.courses.find { it.id == courseIdArg } else null
    }
    val existingAttempt = remember(state.attempts, attemptIdArg) {
        if (attemptIdArg > 0L) state.attempts.find { it.attempt.id == attemptIdArg } else null
    }

    var courseName by remember(existingCourse?.id) { mutableStateOf(existingCourse?.name ?: "") }
    var courseCode by remember(existingCourse?.id) { mutableStateOf(existingCourse?.courseCode ?: "") }
    var creditsText by remember(existingCourse?.id) { mutableStateOf(existingCourse?.credits?.toString() ?: "3") }
    var selectedSemesterId by remember(existingAttempt?.attempt?.id, preselectedSemesterId, state.semesters.size) {
        mutableStateOf(
            existingAttempt?.attempt?.semesterId
                ?: preselectedSemesterId.takeIf { id -> state.semesters.any { it.id == id } }
                ?: state.semesters.lastOrNull()?.id
                ?: -1L
        )
    }
    var isGraded by remember(existingAttempt?.attempt?.id, isRetake) {
        mutableStateOf(if (isRetake) true else existingAttempt?.attempt?.isGraded ?: true)
    }
    var entryMode by remember(existingAttempt?.attempt?.id, isRetake) {
        mutableStateOf(
            when {
                isRetake -> GradeEntryMode.DIRECT
                existingAttempt?.attempt?.specialGrade != null -> GradeEntryMode.SPECIAL
                else -> GradeEntryMode.fromStorage(existingAttempt?.attempt?.gradeEntryMode)
            }
        )
    }
    var selectedSpecialGrade by remember(existingAttempt?.attempt?.id, isRetake) {
        mutableStateOf(
            if (isRetake) "CT" else existingAttempt?.attempt?.specialGrade ?: "CT"
        )
    }
    var directScoreText by remember(existingAttempt?.attempt?.id, isRetake) {
        mutableStateOf(
            if (isRetake || existingAttempt?.attempt?.specialGrade != null) ""
            else existingAttempt?.attempt?.directScore10?.let { Formatters.formatScore10(it) }
                ?: existingAttempt?.attempt?.finalScore10?.let { Formatters.formatScore10(it) }
                ?: ""
        )
    }
    var note by remember(existingAttempt?.attempt?.id, isRetake) {
        mutableStateOf(if (isRetake) "" else existingAttempt?.attempt?.note ?: existingCourse?.note ?: "")
    }

    var nextCompId by remember { mutableStateOf(10) }
    val componentRows = remember(existingAttempt?.attempt?.id, isRetake) {
        mutableStateListOf<EditableComponentRow>().apply {
            val existingComps = existingAttempt?.components?.sortedBy { it.displayOrder }.orEmpty()
            if (!isRetake && existingComps.isNotEmpty()) {
                existingComps.forEachIndexed { idx, c ->
                    add(
                        EditableComponentRow(
                            id = idx + 1,
                            name = c.componentName,
                            weightText = Formatters.formatWeightPercent(c.weightPercent),
                            scoreText = Formatters.formatScore10(c.score10),
                        )
                    )
                }
            } else {
                add(EditableComponentRow(1, "Chuyên cần", "10", "9,0"))
                add(EditableComponentRow(2, "Giữa kỳ", "30", "8,0"))
                add(EditableComponentRow(3, "Cuối kỳ", "60", "8,0"))
            }
        }
    }

    LaunchedEffect(state.semesters) {
        if (selectedSemesterId <= 0L || state.semesters.none { it.id == selectedSemesterId }) {
            state.semesters.lastOrNull()?.let { selectedSemesterId = it.id }
        }
    }

    var semesterMenuExpanded by remember { mutableStateOf(false) }
    var showQuickSemesterDialog by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val parsedComponentInputs = componentRows.mapNotNull { row ->
        val w = Formatters.parseDecimalInput(row.weightText)
        val s = Formatters.parseDecimalInput(row.scoreText)
        if (w != null && s != null) {
            ComponentInput(name = row.name, weightPercent = w, score10 = s)
        } else null
    }
    val allComponentNumbersValid = parsedComponentInputs.size == componentRows.size
    val componentPreview = if (allComponentNumbersValid) {
        GpaCalculator.calculateComponentFinalScore(parsedComponentInputs)
    } else null

    val previewFinalScore = when {
        !isGraded -> null
        entryMode == GradeEntryMode.SPECIAL -> 0.0
        entryMode == GradeEntryMode.DIRECT ->
            Formatters.parseDecimalInput(directScoreText)
                ?.takeIf { it in 0.0..10.0 }
                ?.let { GpaCalculator.roundTo1Decimal(it) }
        else -> componentPreview?.finalScore10
    }
    val previewLetter = when {
        !isGraded -> null
        entryMode == GradeEntryMode.SPECIAL -> LetterGrade.fromSpecialCode(selectedSpecialGrade)
        else -> previewFinalScore?.let { state.gradeScale.score10ToLetterGrade(it) }
    }
    val semantic = LocalSemanticColors.current

    val title = when {
        isRetake -> "Thêm lần học lại / cải thiện"
        existingAttempt != null -> "Chỉnh sửa môn học"
        else -> "Thêm môn học mới"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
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
                            Text(
                                text = "Thông tin môn học",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            OutlinedTextField(
                                value = courseName,
                                onValueChange = { courseName = it; formError = null },
                                label = { Text("Tên môn học *") },
                                singleLine = true,
                                enabled = !isRetake,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("course_name_input"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = courseCode,
                                    onValueChange = { courseCode = it; formError = null },
                                    label = { Text("Mã môn") },
                                    placeholder = { Text("VD: IT201") },
                                    singleLine = true,
                                    enabled = !isRetake,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1.3f).testTag("course_code_input"),
                                )
                                OutlinedTextField(
                                    value = creditsText,
                                    onValueChange = { creditsText = it; formError = null },
                                    label = { Text("Tín chỉ *") },
                                    singleLine = true,
                                    enabled = !isRetake,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).testTag("course_credits_input"),
                                )
                            }

                            if (state.semesters.isEmpty()) {
                                OutlinedButton(
                                    onClick = { showQuickSemesterDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tạo học kỳ mới để tiếp tục")
                                }
                            } else {
                                val selectedSemName = state.semesters.find { it.id == selectedSemesterId }?.name ?: "Chọn học kỳ"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ExposedDropdownMenuBox(
                                        expanded = semesterMenuExpanded,
                                        onExpandedChange = { semesterMenuExpanded = !semesterMenuExpanded },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        OutlinedTextField(
                                            value = selectedSemName,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Học kỳ *") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = semesterMenuExpanded) },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                        )
                                        ExposedDropdownMenu(
                                            expanded = semesterMenuExpanded,
                                            onDismissRequest = { semesterMenuExpanded = false },
                                        ) {
                                            state.semesters.forEach { sem ->
                                                DropdownMenuItem(
                                                    text = { Text("${sem.name} (${sem.academicYear})") },
                                                    onClick = {
                                                        selectedSemesterId = sem.id
                                                        semesterMenuExpanded = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                    IconButton(onClick = { showQuickSemesterDialog = true }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Thêm học kỳ nhanh")
                                    }
                                }
                            }
                        }
                    }
                }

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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Đã có điểm tổng kết",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Tắt nếu môn đang học (không tính GPA)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = isGraded,
                                    onCheckedChange = { isGraded = it; formError = null },
                                    modifier = Modifier.testTag("course_is_graded_switch"),
                                )
                            }

                            if (isGraded) {
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    GradeEntryMode.entries.forEachIndexed { idx, mode ->
                                        SegmentedButton(
                                            selected = entryMode == mode,
                                            onClick = { entryMode = mode; formError = null },
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = idx,
                                                count = GradeEntryMode.entries.size,
                                            ),
                                            modifier = Modifier.testTag("entry_mode_${mode.storageValue.lowercase()}"),
                                        ) {
                                            Text(
                                                text = mode.displayName,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    }
                                }

                                when (entryMode) {
                                    GradeEntryMode.DIRECT -> {
                                        OutlinedTextField(
                                            value = directScoreText,
                                            onValueChange = { directScoreText = it; formError = null },
                                            label = { Text("Điểm học phần hệ 10 (0 – 10) *") },
                                            placeholder = { Text("VD: 8,5") },
                                            supportingText = { Text("Tự động làm tròn đến 1 chữ số thập phân trước khi quy đổi.") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("direct_score_input"),
                                        )
                                    }

                                    GradeEntryMode.SPECIAL -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Chọn điểm đặc biệt (tính như điểm 0, không đạt tín chỉ):",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                LetterGrade.specialEntries.forEach { sp ->
                                                    FilterChip(
                                                        selected = selectedSpecialGrade == sp.label,
                                                        onClick = { selectedSpecialGrade = sp.label },
                                                        label = { Text("${sp.label} – ${sp.fullName}") },
                                                        modifier = Modifier.testTag("special_grade_${sp.label.lowercase()}"),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    GradeEntryMode.COMPONENT -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                text = "Điểm bộ phận và điểm thi làm tròn đến 1 chữ số thập phân; điểm học phần cũng làm tròn đến 1 chữ số thập phân trước khi quy đổi.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            componentRows.forEachIndexed { idx, row ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    OutlinedTextField(
                                                        value = row.name,
                                                        onValueChange = { newName ->
                                                            componentRows[idx] = row.copy(name = newName)
                                                            formError = null
                                                        },
                                                        label = { Text("Thành phần") },
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.weight(1.6f),
                                                    )
                                                    OutlinedTextField(
                                                        value = row.weightText,
                                                        onValueChange = { newW ->
                                                            componentRows[idx] = row.copy(weightText = newW)
                                                            formError = null
                                                        },
                                                        label = { Text("%") },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.weight(0.9f),
                                                    )
                                                    OutlinedTextField(
                                                        value = row.scoreText,
                                                        onValueChange = { newS ->
                                                            componentRows[idx] = row.copy(scoreText = newS)
                                                            formError = null
                                                        },
                                                        label = { Text("Điểm") },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.weight(0.9f),
                                                    )
                                                    if (componentRows.size > 1) {
                                                        IconButton(
                                                            onClick = { componentRows.removeAt(idx) },
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.DeleteOutline,
                                                                contentDescription = "Xóa đầu điểm",
                                                                tint = MaterialTheme.colorScheme.error,
                                                                modifier = Modifier.size(20.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    componentRows.add(
                                                        EditableComponentRow(
                                                            id = nextCompId++,
                                                            name = "Thực hành",
                                                            weightText = "0",
                                                            scoreText = "8,0",
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Thêm đầu điểm thành phần")
                                            }

                                            val isWeightOk = componentPreview?.isValid == true
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isWeightOk) {
                                                    semantic.success.copy(alpha = 0.12f)
                                                } else {
                                                    MaterialTheme.colorScheme.errorContainer
                                                },
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.Top,
                                                ) {
                                                    Icon(
                                                        imageVector = if (isWeightOk) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                                        contentDescription = null,
                                                        tint = if (isWeightOk) semantic.success else MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        if (!allComponentNumbersValid) {
                                                            Text(
                                                                text = "Vui lòng nhập đầy đủ số hợp lệ cho trọng số và điểm thành phần.",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                            )
                                                        } else if (isWeightOk) {
                                                            Text(
                                                                text = "Tổng trọng số: 100% (hợp lệ)",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = semantic.success,
                                                            )
                                                            Text(
                                                                text = "Công thức: ${componentPreview?.formulaText}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                            )
                                                        } else {
                                                            Text(
                                                                text = componentPreview?.errorMessage ?: "",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (previewFinalScore != null && previewLetter != null) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            GradeBadge(grade = previewLetter, size = 46.dp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Kết quả quy đổi dự kiến",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = if (previewLetter.isSpecial) {
                                                        "${previewLetter.label} (${previewLetter.fullName}) → Tính 0,0 hệ 10 • 0,00 hệ 4"
                                                    } else {
                                                        "${Formatters.formatScore10(previewFinalScore)} / 10 → ${previewLetter.label} (${Formatters.formatGpa(previewLetter.defaultGpa4)} hệ 4)"
                                                    },
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú") },
                        placeholder = { Text("VD: Môn tiên quyết, mục tiêu học cải thiện…") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (formError != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = formError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            val trimmedName = courseName.trim()
                            val credits = creditsText.trim().toIntOrNull()
                            when {
                                trimmedName.isEmpty() -> formError = "Tên môn học không được để trống."
                                credits == null || credits <= 0 -> formError = "Số tín chỉ phải là số nguyên lớn hơn 0."
                                selectedSemesterId <= 0L -> formError = "Vui lòng chọn hoặc tạo một học kỳ."
                                isGraded && entryMode == GradeEntryMode.SPECIAL -> {
                                    onSave(
                                        existingCourse?.id,
                                        existingAttempt?.attempt?.id,
                                        courseCode.ifBlank { "MH${(100..999).random()}" },
                                        trimmedName,
                                        credits,
                                        selectedSemesterId,
                                        true,
                                        GradeEntryMode.SPECIAL,
                                        null,
                                        selectedSpecialGrade,
                                        emptyList(),
                                        note,
                                        isRetake,
                                    )
                                }
                                isGraded && entryMode == GradeEntryMode.DIRECT -> {
                                    val score = Formatters.parseDecimalInput(directScoreText)
                                    if (score == null || score < 0.0 || score > 10.0) {
                                        formError = "Điểm hệ 10 phải nằm trong khoảng từ 0 đến 10."
                                    } else {
                                        onSave(
                                            existingCourse?.id,
                                            existingAttempt?.attempt?.id,
                                            courseCode.ifBlank { "MH${(100..999).random()}" },
                                            trimmedName,
                                            credits,
                                            selectedSemesterId,
                                            true,
                                            GradeEntryMode.DIRECT,
                                            GpaCalculator.roundTo1Decimal(score),
                                            null,
                                            emptyList(),
                                            note,
                                            isRetake,
                                        )
                                    }
                                }
                                isGraded && entryMode == GradeEntryMode.COMPONENT -> {
                                    if (!allComponentNumbersValid) {
                                        formError = "Vui lòng nhập đầy đủ số hợp lệ cho mọi điểm thành phần và trọng số."
                                    } else if (componentPreview?.isValid != true) {
                                        formError = componentPreview?.errorMessage ?: "Tổng trọng số phải bằng đúng 100%."
                                    } else {
                                        onSave(
                                            existingCourse?.id,
                                            existingAttempt?.attempt?.id,
                                            courseCode.ifBlank { "MH${(100..999).random()}" },
                                            trimmedName,
                                            credits,
                                            selectedSemesterId,
                                            true,
                                            GradeEntryMode.COMPONENT,
                                            null,
                                            null,
                                            parsedComponentInputs,
                                            note,
                                            isRetake,
                                        )
                                    }
                                }
                                else -> {
                                    onSave(
                                        existingCourse?.id,
                                        existingAttempt?.attempt?.id,
                                        courseCode.ifBlank { "MH${(100..999).random()}" },
                                        trimmedName,
                                        credits,
                                        selectedSemesterId,
                                        false,
                                        GradeEntryMode.DIRECT,
                                        null,
                                        null,
                                        emptyList(),
                                        note,
                                        isRetake,
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_course_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRetake) "Lưu lần học lại" else "Lưu môn học",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (showQuickSemesterDialog) {
        var newSemName by remember { mutableStateOf("") }
        var newSemYear by remember { mutableStateOf("2025–2026") }
        AlertDialog(
            onDismissRequest = { showQuickSemesterDialog = false },
            title = { Text("Thêm học kỳ mới") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newSemName,
                        onValueChange = { newSemName = it },
                        label = { Text("Tên học kỳ") },
                        placeholder = { Text("VD: HK1 2025–2026") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = newSemYear,
                        onValueChange = { newSemYear = it },
                        label = { Text("Năm học") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSemName.isNotBlank()) {
                            onQuickAddSemester(
                                newSemName.trim(),
                                newSemYear.trim().ifBlank { "2025–2026" },
                                (state.semesters.maxOfOrNull { it.displayOrder } ?: 0) + 1,
                            )
                            showQuickSemesterDialog = false
                        }
                    }
                ) { Text("Thêm") }
            },
            dismissButton = {
                TextButton(onClick = { showQuickSemesterDialog = false }) { Text("Hủy") }
            },
        )
    }
}
