package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CourseSortOption
import com.example.data.model.LetterGrade
import com.example.data.model.PassStatusFilter
import com.example.domain.Formatters
import com.example.domain.ResolvedCourseAttempt
import com.example.ui.GpaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalSemanticColors

@Composable
fun CoursesScreen(
    state: GpaUiState.Ready,
    onAddCourse: (Long?) -> Unit,
    onOpenCourseDetail: (Long) -> Unit,
    onOpenSemesterManagement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSemesterId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedLetterGrade by rememberSaveable { mutableStateOf<String?>(null) }
    var passFilter by rememberSaveable { mutableStateOf(PassStatusFilter.ALL) }
    var sortOption by rememberSaveable { mutableStateOf(CourseSortOption.SEMESTER) }
    var showSortMenu by remember { mutableStateOf(false) }

    val semesterOrderMap = remember(state.semesters) {
        state.semesters.mapIndexed { idx, s -> s.id to idx }.toMap()
    }

    val filteredItems by remember(
        state.summary.resolvedAttempts,
        searchQuery,
        selectedSemesterId,
        selectedLetterGrade,
        passFilter,
        sortOption,
        semesterOrderMap,
    ) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            val list = state.summary.resolvedAttempts.filter { item ->
                val matchesSearch = q.isEmpty() ||
                    item.course.name.lowercase().contains(q) ||
                    item.course.courseCode.lowercase().contains(q)
                val matchesSem = selectedSemesterId == null || item.semester.id == selectedSemesterId
                val matchesGrade = selectedLetterGrade == null || item.letterGrade?.label == selectedLetterGrade
                val matchesStatus = when (passFilter) {
                    PassStatusFilter.ALL -> true
                    PassStatusFilter.PASSED -> item.letterGrade?.isPassed == true
                    PassStatusFilter.FAILED -> item.letterGrade != null && !item.letterGrade.isPassed
                    PassStatusFilter.NOT_GRADED -> item.letterGrade == null
                }
                matchesSearch && matchesSem && matchesGrade && matchesStatus
            }
            when (sortOption) {
                CourseSortOption.SEMESTER -> list.sortedWith(
                    compareByDescending<ResolvedCourseAttempt> { semesterOrderMap[it.semester.id] ?: -1 }
                        .thenBy { it.course.name }
                )
                CourseSortOption.NAME -> list.sortedBy { it.course.name.lowercase() }
                CourseSortOption.CREDITS -> list.sortedWith(
                    compareByDescending<ResolvedCourseAttempt> { it.course.credits }.thenBy { it.course.name }
                )
                CourseSortOption.SCORE_DESC -> list.sortedWith(
                    compareByDescending<ResolvedCourseAttempt> {
                        it.effectiveScore10 ?: -1.0
                    }.thenBy { it.course.name }
                )
                CourseSortOption.SCORE_ASC -> list.sortedWith(
                    compareBy<ResolvedCourseAttempt> {
                        it.effectiveScore10 ?: 99.0
                    }.thenBy { it.course.name }
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddCourse(selectedSemesterId) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_course"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm môn học")
            }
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header + Manage Semesters button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Môn học & Học kỳ",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${filteredItems.size} lượt học • ${state.semesters.size} học kỳ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenSemesterManagement,
                            modifier = Modifier.testTag("manage_semesters_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Học kỳ", maxLines = 1)
                        }
                    }
                }

                // Search bar + Sort button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Tìm theo tên hoặc mã môn…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Xóa tìm kiếm")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_courses_input"),
                        )
                        Box {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                IconButton(
                                    onClick = { showSortMenu = true },
                                    modifier = Modifier.testTag("sort_courses_button"),
                                ) {
                                    Icon(Icons.Rounded.Sort, contentDescription = "Sắp xếp")
                                }
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false },
                            ) {
                                CourseSortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.label,
                                                fontWeight = if (sortOption == option) FontWeight.Bold else FontWeight.Normal,
                                                color = if (sortOption == option) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        },
                                        onClick = {
                                            sortOption = option
                                            showSortMenu = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Semester filter chips
                if (state.semesters.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = selectedSemesterId == null,
                                onClick = { selectedSemesterId = null },
                                label = { Text("Tất cả kỳ") },
                            )
                            state.semesters.forEach { sem ->
                                FilterChip(
                                    selected = selectedSemesterId == sem.id,
                                    onClick = {
                                        selectedSemesterId = if (selectedSemesterId == sem.id) null else sem.id
                                    },
                                    label = { Text(sem.name, maxLines = 1) },
                                )
                            }
                        }
                    }
                }

                // Status & letter grade filter chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PassStatusFilter.entries.forEach { status ->
                            FilterChip(
                                selected = passFilter == status,
                                onClick = { passFilter = status },
                                label = { Text(status.label) },
                            )
                        }
                        LetterGrade.entries.forEach { grade ->
                            FilterChip(
                                selected = selectedLetterGrade == grade.label,
                                onClick = {
                                    selectedLetterGrade = if (selectedLetterGrade == grade.label) null else grade.label
                                },
                                label = { Text(grade.label) },
                            )
                        }
                    }
                }

                // List or empty state
                if (filteredItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.MenuBook,
                            title = if (state.courses.isEmpty()) "Chưa có môn học nào" else "Không tìm thấy môn phù hợp",
                            description = if (state.courses.isEmpty()) {
                                "Nhấn nút dấu + bên dưới để thêm môn học mới."
                            } else {
                                "Thử xóa từ khóa tìm kiếm hoặc điều chỉnh bộ lọc học kỳ, điểm chữ."
                            },
                            actionLabel = if (state.courses.isEmpty()) "Thêm môn đầu tiên" else "Xóa bộ lọc",
                            onAction = {
                                if (state.courses.isEmpty()) {
                                    onAddCourse(null)
                                } else {
                                    searchQuery = ""
                                    selectedSemesterId = null
                                    selectedLetterGrade = null
                                    passFilter = PassStatusFilter.ALL
                                }
                            },
                        )
                    }
                } else {
                    items(
                        items = filteredItems,
                        key = { it.attemptWithComponents.attempt.id },
                    ) { item ->
                        CourseAttemptCard(
                            item = item,
                            onClick = { onOpenCourseDetail(item.course.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseAttemptCard(
    item: ResolvedCourseAttempt,
    onClick: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val attempt = item.attemptWithComponents.attempt
    val isRetake = item.totalAttemptsForCourse > 1

    val isFailed = item.letterGrade != null && !item.letterGrade.isPassed
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("course_item_${item.course.courseCode}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFailed) semantic.gradeF.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GradeBadge(grade = item.letterGrade, size = 46.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.course.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.course.courseCode} • ${item.course.credits} TC • ${item.semester.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.letterGrade == null) {
                        StatusPill(
                            text = "Chưa có điểm",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (item.letterGrade.isSpecial) {
                        StatusPill(
                            text = "${item.letterGrade.fullName} (Không đạt)",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    } else if (!item.letterGrade.isPassed) {
                        StatusPill(
                            text = "Không đạt",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    } else {
                        StatusPill(
                            text = "Đạt",
                            containerColor = semantic.success.copy(alpha = 0.14f),
                            contentColor = semantic.success,
                        )
                    }
                    if (isRetake) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = "Lần ${attempt.attemptNumber}/${item.totalAttemptsForCourse}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                    if (item.letterGrade != null && !item.isCountedInCumulative) {
                        StatusPill(
                            text = "Không tính TL",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = when {
                        item.letterGrade?.isSpecial == true -> item.letterGrade.label
                        item.effectiveScore10 != null -> Formatters.formatScore10(item.effectiveScore10)
                        else -> "–"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (item.letterGrade?.isSpecial == true) semantic.gradeF else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (item.gpa4 != null) "${Formatters.formatGpa(item.gpa4)} / 4" else "hệ 10",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
