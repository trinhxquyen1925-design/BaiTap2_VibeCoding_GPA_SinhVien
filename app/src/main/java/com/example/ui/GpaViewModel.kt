package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttemptWithComponents
import com.example.data.model.ComponentInput
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.GradeEntryMode
import com.example.data.model.RetakePolicy
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity
import com.example.data.repository.GpaRepository
import com.example.domain.AcademicSummary
import com.example.domain.GpaCalculator
import com.example.domain.GradeScale
import com.example.domain.ReportFormatter
import com.example.domain.SimulationResult
import com.example.domain.TargetForecastResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GpaUiState {
    data object Loading : GpaUiState

    data class Ready(
        val settings: AppSettingsEntity,
        val gradeScale: GradeScale,
        val retakePolicy: RetakePolicy,
        val semesters: List<SemesterEntity>,
        val courses: List<CourseEntity>,
        val attempts: List<AttemptWithComponents>,
        val simulatedCourses: List<SimulatedCourseEntity>,
        val summary: AcademicSummary,
        val targetForecast: TargetForecastResult,
        val simulationResult: SimulationResult,
        val sampleCourseCount: Int,
        val sampleSimulatedCount: Int,
    ) : GpaUiState
}

private data class RepoSnapshot(
    val semesters: List<SemesterEntity>,
    val courses: List<CourseEntity>,
    val attempts: List<AttemptWithComponents>,
    val simulatedCourses: List<SimulatedCourseEntity>,
    val settings: AppSettingsEntity,
)

class GpaViewModel(private val repository: GpaRepository) : ViewModel() {

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    private val _goalsTabIndex = MutableStateFlow(0)
    val goalsTabIndex: StateFlow<Int> = _goalsTabIndex

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private val snapshotFlow = combine(
        repository.semesters,
        repository.courses,
        repository.attemptsWithComponents,
        repository.simulatedCourses,
        repository.settings,
    ) { semesters, courses, attempts, simulated, settings ->
        RepoSnapshot(semesters, courses, attempts, simulated, settings)
    }

    val uiState: StateFlow<GpaUiState> = combine(
        snapshotFlow,
        repository.sampleCourseCount,
        repository.sampleSimulatedCount,
    ) { snap, sampleCourses, sampleSim ->
        val gradeScale = GradeScale.fromSettings(snap.settings)
        val retakePolicy = RetakePolicy.fromStorage(snap.settings.retakePolicy)
        val summary = GpaCalculator.calculateAcademicSummary(
            semesters = snap.semesters,
            courses = snap.courses,
            attempts = snap.attempts,
            gradeScale = gradeScale,
            retakePolicy = retakePolicy,
            totalProgramCredits = snap.settings.totalProgramCredits,
        )
        val forecast = GpaCalculator.forecastTargetGpa(
            currentQualityPoints = summary.cumulativeQualityPoints,
            currentCredits = summary.totalAttemptedCredits,
            targetGpa = snap.settings.defaultTargetGpa,
            plannedCredits = snap.settings.plannedNextCredits,
        )
        val simResult = GpaCalculator.simulateNextSemester(
            currentQualityPoints = summary.cumulativeQualityPoints,
            currentCredits = summary.totalAttemptedCredits,
            simulatedCourses = snap.simulatedCourses,
            gradeScale = gradeScale,
        )
        GpaUiState.Ready(
            settings = snap.settings,
            gradeScale = gradeScale,
            retakePolicy = retakePolicy,
            semesters = snap.semesters,
            courses = snap.courses,
            attempts = snap.attempts,
            simulatedCourses = snap.simulatedCourses,
            summary = summary,
            targetForecast = forecast,
            simulationResult = simResult,
            sampleCourseCount = sampleCourses,
            sampleSimulatedCount = sampleSim,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GpaUiState.Loading,
    )

    fun setGoalsTab(index: Int) {
        _goalsTabIndex.value = index.coerceIn(0, 1)
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = (uiState.value as? GpaUiState.Ready)?.settings ?: return@launch
            repository.updateSettings(current.copy(isDarkMode = enabled))
        }
    }

    fun updateProfileAndDefaults(
        studentName: String,
        studentId: String,
        className: String,
        university: String,
        totalProgramCredits: Int,
        defaultTargetGpa: Double,
        plannedNextCredits: Int,
    ) {
        viewModelScope.launch {
            val current = (uiState.value as? GpaUiState.Ready)?.settings ?: AppSettingsEntity()
            repository.updateSettings(
                current.copy(
                    studentName = studentName.trim(),
                    studentId = studentId.trim(),
                    className = className.trim(),
                    university = university.trim(),
                    totalProgramCredits = totalProgramCredits.coerceAtLeast(1),
                    defaultTargetGpa = defaultTargetGpa.coerceIn(0.0, 4.0),
                    plannedNextCredits = plannedNextCredits.coerceAtLeast(1),
                )
            )
            _events.emit("Đã lưu thông tin cá nhân và cài đặt.")
        }
    }

    fun updateGoalInputs(targetGpa: Double, plannedCredits: Int) {
        viewModelScope.launch {
            val current = (uiState.value as? GpaUiState.Ready)?.settings ?: return@launch
            repository.updateSettings(
                current.copy(
                    defaultTargetGpa = targetGpa.coerceIn(0.0, 4.0),
                    plannedNextCredits = plannedCredits.coerceAtLeast(1),
                )
            )
        }
    }

    fun updateRetakePolicy(policy: RetakePolicy) {
        viewModelScope.launch {
            val current = (uiState.value as? GpaUiState.Ready)?.settings ?: return@launch
            repository.updateSettings(current.copy(retakePolicy = policy.storageValue))
            _events.emit("Đã chuyển quy tắc học lại sang: ${policy.displayName}")
        }
    }

    fun updateGradeScale(scale: GradeScale) {
        viewModelScope.launch {
            val validation = scale.validate()
            if (validation != null) {
                _events.emit(validation)
                return@launch
            }
            val current = (uiState.value as? GpaUiState.Ready)?.settings ?: return@launch
            repository.updateSettings(
                current.copy(
                    gradeAPlusMin = scale.aPlusMin,
                    gradeAMin = scale.aMin,
                    gradeBPlusMin = scale.bPlusMin,
                    gradeBMin = scale.bMin,
                    gradeCPlusMin = scale.cPlusMin,
                    gradeCMin = scale.cMin,
                    gradeDPlusMin = scale.dPlusMin,
                    gradeDMin = scale.dMin,
                )
            )
            _events.emit("Đã cập nhật thang quy đổi điểm và tính lại toàn bộ GPA.")
        }
    }

    fun saveSemester(id: Long = 0L, name: String, academicYear: String, displayOrder: Int) {
        viewModelScope.launch {
            repository.saveSemester(id, name, academicYear, displayOrder)
            _events.emit(if (id == 0L) "Đã thêm học kỳ \"$name\"." else "Đã cập nhật học kỳ \"$name\".")
        }
    }

    fun deleteSemester(semester: SemesterEntity) {
        viewModelScope.launch {
            repository.deleteSemester(semester)
            _events.emit("Đã xóa học kỳ \"${semester.name}\".")
        }
    }

    suspend fun countAttemptsInSemester(semesterId: Long): Int =
        repository.countAttemptsInSemester(semesterId)

    fun saveCourseAndAttempt(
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
        onSaved: (Long) -> Unit,
    ) {
        viewModelScope.launch {
            repository.saveCourseAndAttempt(
                existingCourseId = existingCourseId,
                existingAttemptId = existingAttemptId,
                courseCode = courseCode,
                courseName = courseName,
                credits = credits,
                semesterId = semesterId,
                isGraded = isGraded,
                gradeEntryMode = gradeEntryMode,
                directScore10 = directScore10,
                specialGrade = specialGrade,
                components = components,
                note = note,
                isRetake = isRetake,
            )
            val msg = when {
                isRetake -> "Đã thêm lần học lại/cải thiện cho \"$courseName\"."
                existingAttemptId != null -> "Đã cập nhật môn \"$courseName\"."
                else -> "Đã thêm môn \"$courseName\"."
            }
            _events.emit(msg)
            onSaved(existingCourseId ?: 0L)
        }
    }

    fun deleteAttempt(attempt: CourseAttemptEntity) {
        viewModelScope.launch {
            repository.deleteAttempt(attempt)
            _events.emit("Đã xóa lần học.")
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.deleteCourse(course)
            _events.emit("Đã xóa môn \"${course.name}\" và toàn bộ lịch sử học.")
        }
    }

    fun addSimulatedCourse(name: String, code: String, credits: Int, expectedScore10: Double, note: String) {
        viewModelScope.launch {
            repository.saveSimulatedCourse(
                SimulatedCourseEntity(
                    name = name,
                    courseCode = code,
                    credits = credits,
                    expectedScore10 = expectedScore10.coerceIn(0.0, 10.0),
                    note = note,
                    isSample = false,
                )
            )
            _events.emit("Đã thêm môn mô phỏng \"$name\".")
        }
    }

    fun updateSimulatedCourse(course: SimulatedCourseEntity) {
        viewModelScope.launch {
            repository.updateSimulatedCourse(course)
        }
    }

    fun deleteSimulatedCourse(course: SimulatedCourseEntity) {
        viewModelScope.launch {
            repository.deleteSimulatedCourse(course)
            _events.emit("Đã xóa môn mô phỏng \"${course.name}\".")
        }
    }

    fun convertSimulatedToReal(
        simulated: SimulatedCourseEntity,
        semesterId: Long,
        saveAsGraded: Boolean,
    ) {
        viewModelScope.launch {
            repository.convertSimulatedToRealCourse(simulated, semesterId, saveAsGraded)
            _events.emit("Đã chuyển \"${simulated.name}\" thành môn học chính thức.")
        }
    }

    fun createSampleData() {
        viewModelScope.launch {
            repository.createSampleData()
            _events.emit("Đã tạo lại dữ liệu mẫu gồm 4 học kỳ và 26 môn học.")
        }
    }

    fun clearSampleData() {
        viewModelScope.launch {
            repository.clearSampleData()
            _events.emit("Đã xóa toàn bộ dữ liệu mẫu. Dữ liệu cá nhân được giữ nguyên.")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _events.emit("Đã xóa toàn bộ dữ liệu học tập.")
        }
    }

    fun buildShareReportText(): String {
        val state = uiState.value as? GpaUiState.Ready ?: return ""
        return ReportFormatter.buildTextReport(state.settings, state.summary)
    }

    class Factory(private val repository: GpaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GpaViewModel::class.java)) {
                return GpaViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
