package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.RetakePolicy
import com.example.domain.Formatters
import com.example.domain.GradeScale
import com.example.ui.GpaUiState
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.SectionHeader

@Composable
fun ProfileSettingsScreen(
    state: GpaUiState.Ready,
    onSaveProfile: (
        name: String,
        studentId: String,
        className: String,
        university: String,
        totalCredits: Int,
        defaultTargetGpa: Double,
        plannedNextCredits: Int,
    ) -> Unit,
    onUpdateRetakePolicy: (RetakePolicy) -> Unit,
    onUpdateGradeScale: (GradeScale) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onCreateSampleData: () -> Unit,
    onClearSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onBuildShareReport: () -> String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    var studentName by remember(state.settings.studentName) { mutableStateOf(state.settings.studentName) }
    var studentId by remember(state.settings.studentId) { mutableStateOf(state.settings.studentId) }
    var className by remember(state.settings.className) { mutableStateOf(state.settings.className) }
    var university by remember(state.settings.university) { mutableStateOf(state.settings.university) }
    var totalCreditsText by remember(state.settings.totalProgramCredits) { mutableStateOf(state.settings.totalProgramCredits.toString()) }
    var targetGpaText by remember(state.settings.defaultTargetGpa) { mutableStateOf(Formatters.formatGpa(state.settings.defaultTargetGpa)) }
    var profileErr by remember { mutableStateOf<String?>(null) }

    var showGradeScaleDialog by remember { mutableStateOf(false) }
    var showShareWarningDialog by remember { mutableStateOf(false) }
    var showClearSampleConfirm by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }
    var showSeedConfirm by remember { mutableStateOf(false) }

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
                        text = "Cá nhân & Cài đặt",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Mọi dữ liệu được lưu cục bộ trên thiết bị, hoàn toàn ngoại tuyến.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Student profile form
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Thông tin sinh viên", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it },
                            label = { Text("Họ và tên hiển thị") },
                            placeholder = { Text("VD: Nguyễn Văn A") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = studentId,
                                onValueChange = { studentId = it },
                                label = { Text("Mã sinh viên") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = className,
                                onValueChange = { className = it },
                                label = { Text("Lớp") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        OutlinedTextField(
                            value = university,
                            onValueChange = { university = it },
                            label = { Text("Trường") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = totalCreditsText,
                                onValueChange = { totalCreditsText = it; profileErr = null },
                                label = { Text("Tổng TC CTĐT") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = targetGpaText,
                                onValueChange = { targetGpaText = it; profileErr = null },
                                label = { Text("GPA mục tiêu") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (profileErr != null) {
                            Text(profileErr ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                val tc = totalCreditsText.trim().toIntOrNull()
                                val target = Formatters.parseDecimalInput(targetGpaText)
                                when {
                                    tc == null || tc <= 0 -> profileErr = "Tổng tín chỉ chương trình đào tạo phải lớn hơn 0."
                                    target == null || target !in 0.0..4.0 -> profileErr = "GPA mục tiêu phải từ 0,00 đến 4,00."
                                    else -> onSaveProfile(
                                        studentName,
                                        studentId,
                                        className,
                                        university,
                                        tc,
                                        target,
                                        state.settings.plannedNextCredits,
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lưu thông tin")
                        }
                    }
                }
            }

            // Retake Policy & Grade Scale & Dark Mode
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeader(title = "Quy tắc tính điểm & Giao diện")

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
                                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Chế độ tối", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("Giảm chói khi học buổi tối", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = state.settings.isDarkMode,
                                onCheckedChange = onToggleDarkMode,
                                modifier = Modifier.testTag("dark_mode_switch"),
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Cách tính tích lũy khi học lại / cải thiện",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        RetakePolicy.entries.forEach { policy ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateRetakePolicy(policy) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                RadioButton(
                                    selected = state.retakePolicy == policy,
                                    onClick = { onUpdateRetakePolicy(policy) },
                                )
                                Column(modifier = Modifier.padding(top = 8.dp)) {
                                    Text(
                                        text = policy.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = policy.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.Grade, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text("Thang quy đổi điểm TNUT", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Điểm học phần làm tròn 1 chữ số thập phân", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            TextButton(
                                onClick = { showGradeScaleDialog = true },
                                modifier = Modifier.testTag("edit_grade_scale_button"),
                            ) {
                                Text("Chỉnh sửa")
                            }
                        }
                        val s = state.gradeScale
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ScaleRow("A+ (4,0)", "${Formatters.formatScore10(s.aPlusMin)} – 10,0 • Đạt")
                            ScaleRow("A  (3,7)", "${Formatters.formatScore10(s.aMin)} – ${Formatters.formatScore10(s.aPlusMin - 0.1)} • Đạt")
                            ScaleRow("B+ (3,5)", "${Formatters.formatScore10(s.bPlusMin)} – ${Formatters.formatScore10(s.aMin - 0.1)} • Đạt")
                            ScaleRow("B  (3,0)", "${Formatters.formatScore10(s.bMin)} – ${Formatters.formatScore10(s.bPlusMin - 0.1)} • Đạt")
                            ScaleRow("C+ (2,5)", "${Formatters.formatScore10(s.cPlusMin)} – ${Formatters.formatScore10(s.bMin - 0.1)} • Đạt")
                            ScaleRow("C  (2,0)", "${Formatters.formatScore10(s.cMin)} – ${Formatters.formatScore10(s.cPlusMin - 0.1)} • Đạt")
                            ScaleRow("D+ (1,5)", "${Formatters.formatScore10(s.dPlusMin)} – ${Formatters.formatScore10(s.cMin - 0.1)} • Đạt")
                            ScaleRow("D  (1,0)", "${Formatters.formatScore10(s.dMin)} – ${Formatters.formatScore10(s.dPlusMin - 0.1)} • Đạt")
                            ScaleRow("F  (0,0)", "Dưới ${Formatters.formatScore10(s.dMin)} • Không đạt")
                            ScaleRow("CT / DC", "Cấm thi / Đình chỉ thi • Tính 0,0, Không đạt")
                        }
                    }
                }
            }

            // Share report
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeader(
                            title = "Chia sẻ báo cáo học tập",
                            subtitle = "Xuất văn bản tóm tắt GPA, xếp loại, tín chỉ và điểm từng học kỳ",
                        )
                        Button(
                            onClick = { showShareWarningDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("share_report_button"),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Chia sẻ báo cáo kết quả học tập")
                        }
                    }
                }
            }

            // Sample data & reset
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeader(
                            title = "Quản lý dữ liệu",
                            subtitle = "Hiện có ${state.sampleCourseCount} môn mẫu tách biệt với dữ liệu tự nhập",
                        )
                        OutlinedButton(
                            onClick = { showSeedConfirm = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tạo lại dữ liệu mẫu (4 kỳ, 26 môn)")
                        }
                        OutlinedButton(
                            onClick = { showClearSampleConfirm = true },
                            enabled = state.sampleCourseCount > 0 || state.sampleSimulatedCount > 0,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Chỉ xóa dữ liệu mẫu")
                        }
                        Button(
                            onClick = { showClearAllConfirm = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Xóa toàn bộ dữ liệu")
                        }
                    }
                }
            }
        }
    }

    if (showGradeScaleDialog) {
        EditGradeScaleDialog(
            current = state.gradeScale,
            onSave = { newScale ->
                onUpdateGradeScale(newScale)
                showGradeScaleDialog = false
            },
            onDismiss = { showGradeScaleDialog = false },
        )
    }

    if (showShareWarningDialog) {
        ConfirmDialog(
            title = "Lưu ý trước khi chia sẻ",
            message = "Báo cáo chia sẻ có thể chứa thông tin cá nhân (họ tên, mã sinh viên, lớp, trường) và điểm số học tập của bạn. Bạn có chắc muốn tiếp tục?",
            confirmLabel = "Tiếp tục chia sẻ",
            onConfirm = {
                showShareWarningDialog = false
                val report = onBuildShareReport()
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Báo cáo kết quả học tập - GPA Sinh Viên")
                    putExtra(Intent.EXTRA_TEXT, report)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ báo cáo kết quả học tập"))
            },
            onDismiss = { showShareWarningDialog = false },
        )
    }

    if (showSeedConfirm) {
        ConfirmDialog(
            title = "Tạo lại dữ liệu mẫu?",
            message = "Ứng dụng sẽ làm mới bộ dữ liệu mẫu gồm 4 học kỳ, 26 môn học (đủ A+ đến F, CT, học lại, cải thiện và môn chưa điểm). Dữ liệu bạn tự nhập không bị xóa.",
            confirmLabel = "Tạo dữ liệu mẫu",
            onConfirm = {
                showSeedConfirm = false
                onCreateSampleData()
            },
            onDismiss = { showSeedConfirm = false },
        )
    }

    if (showClearSampleConfirm) {
        ConfirmDialog(
            title = "Xóa dữ liệu mẫu?",
            message = "Chỉ các học kỳ, môn học và mô phỏng mẫu được xóa. Mọi dữ liệu bạn tự thêm sẽ được giữ nguyên.",
            confirmLabel = "Xóa dữ liệu mẫu",
            isDestructive = true,
            onConfirm = {
                showClearSampleConfirm = false
                onClearSampleData()
            },
            onDismiss = { showClearSampleConfirm = false },
        )
    }

    if (showClearAllConfirm) {
        ConfirmDialog(
            title = "Xóa toàn bộ dữ liệu?",
            message = "Cảnh báo: Toàn bộ học kỳ, môn học, điểm thành phần, lịch sử học lại và môn mô phỏng sẽ bị xóa vĩnh viễn không thể khôi phục!",
            confirmLabel = "Xóa tất cả",
            isDestructive = true,
            onConfirm = {
                showClearAllConfirm = false
                onClearAllData()
            },
            onDismiss = { showClearAllConfirm = false },
        )
    }
}

@Composable
private fun ScaleRow(grade: String, rangeText: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(grade, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Text(rangeText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EditGradeScaleDialog(
    current: GradeScale,
    onSave: (GradeScale) -> Unit,
    onDismiss: () -> Unit,
) {
    var aPlusText by remember { mutableStateOf(Formatters.formatScore10(current.aPlusMin)) }
    var aText by remember { mutableStateOf(Formatters.formatScore10(current.aMin)) }
    var bPlusText by remember { mutableStateOf(Formatters.formatScore10(current.bPlusMin)) }
    var bText by remember { mutableStateOf(Formatters.formatScore10(current.bMin)) }
    var cPlusText by remember { mutableStateOf(Formatters.formatScore10(current.cPlusMin)) }
    var cText by remember { mutableStateOf(Formatters.formatScore10(current.cMin)) }
    var dPlusText by remember { mutableStateOf(Formatters.formatScore10(current.dPlusMin)) }
    var dText by remember { mutableStateOf(Formatters.formatScore10(current.dMin)) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh thang quy đổi điểm", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Khi lưu, toàn bộ điểm chữ, GPA và thống kê sẽ tự động tính lại.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = aPlusText, onValueChange = { aPlusText = it; err = null }, label = { Text("A+ (4,0)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = aText, onValueChange = { aText = it; err = null }, label = { Text("A (3,7)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bPlusText, onValueChange = { bPlusText = it; err = null }, label = { Text("B+ (3,5)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bText, onValueChange = { bText = it; err = null }, label = { Text("B (3,0)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cPlusText, onValueChange = { cPlusText = it; err = null }, label = { Text("C+ (2,5)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = cText, onValueChange = { cText = it; err = null }, label = { Text("C (2,0)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dPlusText, onValueChange = { dPlusText = it; err = null }, label = { Text("D+ (1,5)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dText, onValueChange = { dText = it; err = null }, label = { Text("D (1,0)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                if (err != null) {
                    Text(err ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                TextButton(
                    onClick = {
                        aPlusText = "9,0"; aText = "8,5"; bPlusText = "8,0"; bText = "7,0"
                        cPlusText = "6,5"; cText = "5,5"; dPlusText = "5,0"; dText = "4,0"
                        err = null
                    },
                ) { Text("Khôi phục mặc định TNUT") }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val values = listOf(aPlusText, aText, bPlusText, bText, cPlusText, cText, dPlusText, dText)
                        .map { Formatters.parseDecimalInput(it) }
                    if (values.any { it == null }) {
                        err = "Vui lòng nhập đầy đủ số hợp lệ."
                    } else {
                        val candidate = GradeScale(
                            aPlusMin = values[0]!!,
                            aMin = values[1]!!,
                            bPlusMin = values[2]!!,
                            bMin = values[3]!!,
                            cPlusMin = values[4]!!,
                            cMin = values[5]!!,
                            dPlusMin = values[6]!!,
                            dMin = values[7]!!,
                        )
                        val validation = candidate.validate()
                        if (validation != null) {
                            err = validation
                        } else {
                            onSave(candidate)
                        }
                    }
                },
            ) { Text("Áp dụng") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}
