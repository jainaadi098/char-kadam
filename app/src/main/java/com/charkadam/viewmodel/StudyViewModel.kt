package com.charkadam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.charkadam.data.local.entity.DomainEntity
import com.charkadam.data.local.entity.TaskEntity
import com.charkadam.data.local.entity.TaskStatus
import com.charkadam.data.local.model.CompletedTaskItem
import com.charkadam.data.local.model.DomainProgress
import com.charkadam.data.repository.StudyRepository
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    // -------------------------------------------------------------------------
    // Domains & Tasks State
    // -------------------------------------------------------------------------

    /**
     * Live progress for each domain (`total_tasks` and `completed_tasks` computed dynamically).
     */
    val domainProgress: StateFlow<List<DomainProgress>> =
        repository.observeDomainProgress()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    val domains: StateFlow<List<DomainEntity>> =
        repository.observeAllDomains()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    /**
     * `null` while loading initial DB count; `false` triggers first-launch setup gate.
     */
    val hasDomains: StateFlow<Boolean?> =
        repository.observeDomainCount()
            .map<Int, Boolean?> { count -> count > 0 }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    private val _hasCompletedSplash = MutableStateFlow(false)
    val hasCompletedSplash: StateFlow<Boolean> = _hasCompletedSplash.asStateFlow()

    private val _isSetupBypassed = MutableStateFlow(false)
    val isSetupBypassed: StateFlow<Boolean> = _isSetupBypassed.asStateFlow()

    private val _isLoadingTemplate = MutableStateFlow(false)
    val isLoadingTemplate: StateFlow<Boolean> = _isLoadingTemplate.asStateFlow()

    /**
     * Tasks grouped by `domainId` for expandable domain cards and management lists.
     */
    val tasksByDomain: StateFlow<Map<Long, List<TaskEntity>>> =
        repository.observeAllTasks()
            .map { tasks -> tasks.groupBy { it.domainId } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap()
            )

    /**
     * Number of tasks completed today (for the daily `X / 4 Kadam Aaj` counter).
     */
    val todayCompletedCount: StateFlow<Int> =
        repository.observeCompletedCountForDate(StudyRepository.todayIso())
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = 0
            )

    // -------------------------------------------------------------------------
    // Calendar 4-Level Intensity State
    // -------------------------------------------------------------------------

    private val _selectedYearMonth = MutableStateFlow(YearMonth.now())
    val selectedYearMonth: StateFlow<YearMonth> = _selectedYearMonth.asStateFlow()

    /**
     * Raw `YYYY-MM-DD -> completed task count` map for the visible month.
     */
    val calendarTaskCounts: StateFlow<Map<String, Int>> =
        _selectedYearMonth
            .flatMapLatest { yearMonth ->
                repository.observeCalendarIntensityMap(yearMonth.toString())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap()
            )

    /**
     * 4-level calendar intensity map (`YYYY-MM-DD -> 1..4`) for the visible month:
     * `0` (absent) = blank, `1` = Level 1, `2` = Level 2, `3` = Level 3, `4` = 4+ (Char Kadam).
     */
    val calendarIntensityMap: StateFlow<Map<String, Int>> =
        calendarTaskCounts
            .map { counts ->
                counts.mapValues { (_, count) -> mapCountToIntensityLevel(count) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap()
            )

    // -------------------------------------------------------------------------
    // Tapped Date Tasks State
    // -------------------------------------------------------------------------

    private val _selectedDate = MutableStateFlow<String?>(null)
    val selectedDate: StateFlow<String?> = _selectedDate.asStateFlow()

    val completedTasksForSelectedDate: StateFlow<List<CompletedTaskItem>> =
        _selectedDate
            .flatMapLatest { date ->
                if (date.isNullOrBlank()) {
                    flowOf(emptyList())
                } else {
                    repository.observeCompletedTasksForDate(date)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    // -------------------------------------------------------------------------
    // Onboarding & Splash Actions
    // -------------------------------------------------------------------------

    fun completeSplash() {
        _hasCompletedSplash.value = true
    }

    fun startFresh() {
        _isSetupBypassed.value = true
    }

    fun loadStarterTemplate() {
        if (_isLoadingTemplate.value) return
        _isLoadingTemplate.value = true
        viewModelScope.launch {
            try {
                repository.loadStarterTemplate()
                _isSetupBypassed.value = true
            } finally {
                _isLoadingTemplate.value = false
            }
        }
    }

    // -------------------------------------------------------------------------
    // Calendar Controls
    // -------------------------------------------------------------------------

    fun selectMonth(yearMonth: YearMonth) {
        _selectedYearMonth.value = yearMonth
    }

    fun previousMonth() {
        _selectedYearMonth.value = _selectedYearMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _selectedYearMonth.value = _selectedYearMonth.value.plusMonths(1)
    }

    fun selectDate(date: String?) {
        _selectedDate.value = date?.takeIf { it.isNotBlank() }
    }

    fun clearSelectedDate() {
        _selectedDate.value = null
    }

    // -------------------------------------------------------------------------
    // Domain CRUD Actions
    // -------------------------------------------------------------------------

    fun addDomain(
        name: String,
        colorHex: String = DomainEntity.DEFAULT_COLOR_HEX
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            repository.addDomain(
                name = trimmedName,
                colorHex = colorHex.ifBlank { DomainEntity.DEFAULT_COLOR_HEX }
            )
        }
    }

    fun updateDomain(domain: DomainEntity) {
        val trimmedName = domain.name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            repository.updateDomain(domain.copy(name = trimmedName))
        }
    }

    fun updateDomain(
        domainId: Long,
        newName: String,
        newColorHex: String
    ) {
        val trimmedName = newName.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            val existing = repository.getDomainById(domainId) ?: return@launch
            repository.updateDomain(
                existing.copy(
                    name = trimmedName,
                    colorHex = newColorHex.ifBlank { existing.colorHex }
                )
            )
        }
    }

    fun deleteDomain(domain: DomainEntity) {
        viewModelScope.launch {
            repository.deleteDomain(domain)
        }
    }

    fun deleteDomainById(domainId: Long) {
        viewModelScope.launch {
            repository.deleteDomainById(domainId)
        }
    }

    // -------------------------------------------------------------------------
    // Task CRUD & Completion Actions
    // -------------------------------------------------------------------------

    fun addTask(
        domainId: Long,
        title: String,
        deadline: String? = null
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return

        viewModelScope.launch {
            repository.addTask(
                domainId = domainId,
                title = trimmedTitle,
                deadline = deadline?.trim()?.takeIf { it.isNotEmpty() }
            )
        }
    }

    /**
     * Single-Domain Group Add: splits newline-separated task titles and inserts
     * each non-blank line as a separate [TaskEntity] row in [domainId].
     */
    fun addTasksBulk(domainId: Long, rawTitles: String) {
        val titles = rawTitles.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (titles.isEmpty()) return

        viewModelScope.launch {
            repository.addTasksBulk(domainId = domainId, titles = titles)
        }
    }

    fun updateTask(task: TaskEntity) {
        val trimmedTitle = task.title.trim()
        if (trimmedTitle.isEmpty()) return

        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    title = trimmedTitle,
                    deadline = task.deadline?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    fun moveTaskToDomain(taskId: Long, newDomainId: Long) {
        viewModelScope.launch {
            repository.moveTaskToDomain(taskId = taskId, newDomainId = newDomainId)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun deleteTaskById(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTaskById(taskId)
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        val markCompleted = task.status != TaskStatus.MASTERED
        toggleTaskCompletion(taskId = task.id, isCompleted = markCompleted)
    }

    fun toggleTaskCompletion(
        taskId: Long,
        isCompleted: Boolean,
        completedDate: String = StudyRepository.todayIso()
    ) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(
                taskId = taskId,
                isCompleted = isCompleted,
                completedDate = completedDate
            )
        }
    }

    companion object {
        const val DAILY_GOAL_STEPS = 4
        const val MAX_INTENSITY_LEVEL = 4
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        fun mapCountToIntensityLevel(taskCount: Int): Int =
            taskCount.coerceIn(0, MAX_INTENSITY_LEVEL)

        fun factory(repository: StudyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(StudyViewModel::class.java)) {
                        return StudyViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}
