package com.charkadam.data.repository

import com.charkadam.data.local.dao.StudyDao
import com.charkadam.data.local.entity.DomainEntity
import com.charkadam.data.local.entity.TaskEntity
import com.charkadam.data.local.entity.TaskStatus
import com.charkadam.data.local.model.CalendarDayCount
import com.charkadam.data.local.model.CompletedTaskItem
import com.charkadam.data.local.model.DomainProgress
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudyRepository(
    private val studyDao: StudyDao
) {

    // -------------------------------------------------------------------------
    // Reactive Queries
    // -------------------------------------------------------------------------

    fun observeDomainProgress(): Flow<List<DomainProgress>> =
        studyDao.observeDomainProgress()

    fun observeAllDomains(): Flow<List<DomainEntity>> =
        studyDao.observeAllDomains()

    fun observeDomainCount(): Flow<Int> =
        studyDao.observeDomainCount()

    fun observeAllTasks(): Flow<List<TaskEntity>> =
        studyDao.observeAllTasks()

    fun observeTasksForDomain(domainId: Long): Flow<List<TaskEntity>> =
        studyDao.observeTasksByDomain(domainId)

    /**
     * Raw `(completed_at, task_count)` rows for a month in `YYYY-MM` format.
     */
    fun observeCalendarIntensity(yearMonth: String): Flow<List<CalendarDayCount>> =
        studyDao.observeCalendarIntensity(yearMonth)

    /**
     * Convenience map of `YYYY-MM-DD -> completed task count` for the 4-level calendar grid.
     */
    fun observeCalendarIntensityMap(yearMonth: String): Flow<Map<String, Int>> =
        studyDao.observeCalendarIntensity(yearMonth).map { rows ->
            rows.associate { it.completedAt to it.taskCount }
        }

    fun observeCompletedTasksForDate(selectedDate: String): Flow<List<CompletedTaskItem>> =
        studyDao.observeCompletedTasksForDate(selectedDate)

    fun observeCompletedCountForDate(date: String = todayIso()): Flow<Int> =
        studyDao.observeCompletedCountForDate(date)

    // -------------------------------------------------------------------------
    // Domain Operations
    // -------------------------------------------------------------------------

    suspend fun hasDomains(): Boolean =
        studyDao.getDomainCount() > 0

    suspend fun getDomainById(domainId: Long): DomainEntity? =
        studyDao.getDomainById(domainId)

    suspend fun addDomain(
        name: String,
        colorHex: String = DomainEntity.DEFAULT_COLOR_HEX,
        createdAt: String = todayIso()
    ): Long = studyDao.insertDomain(
        DomainEntity(
            name = name.trim(),
            colorHex = colorHex,
            createdAt = createdAt
        )
    )

    suspend fun addDomains(domains: List<DomainEntity>): List<Long> =
        studyDao.insertDomains(domains)

    suspend fun updateDomain(domain: DomainEntity) =
        studyDao.updateDomain(domain.copy(name = domain.name.trim()))

    suspend fun deleteDomain(domain: DomainEntity) =
        studyDao.deleteDomain(domain)

    suspend fun deleteDomainById(domainId: Long) =
        studyDao.deleteDomainById(domainId)

    // -------------------------------------------------------------------------
    // Task Operations
    // -------------------------------------------------------------------------

    suspend fun getTaskById(taskId: Long): TaskEntity? =
        studyDao.getTaskById(taskId)

    suspend fun addTask(
        domainId: Long,
        title: String,
        deadline: String? = null,
        status: String = TaskStatus.NOT_STARTED
    ): Long = studyDao.insertTask(
        TaskEntity(
            domainId = domainId,
            title = title.trim(),
            status = status,
            deadline = deadline?.takeIf { it.isNotBlank() },
            completedAt = if (status == TaskStatus.MASTERED) todayIso() else null
        )
    )

    suspend fun addTasks(tasks: List<TaskEntity>): List<Long> =
        studyDao.insertTasks(tasks)

    suspend fun updateTask(task: TaskEntity) =
        studyDao.updateTask(
            task.copy(
                title = task.title.trim(),
                deadline = task.deadline?.takeIf { it.isNotBlank() }
            )
        )

    suspend fun deleteTask(task: TaskEntity) =
        studyDao.deleteTask(task)

    suspend fun deleteTaskById(taskId: Long) =
        studyDao.deleteTaskById(taskId)

    suspend fun moveTaskToDomain(taskId: Long, newDomainId: Long) =
        studyDao.moveTaskToDomain(taskId = taskId, newDomainId = newDomainId)

    /**
     * Checking a task sets `status = 'MASTERED'` and `completed_at = completedDate`;
     * unchecking resets `status = 'NOT_STARTED'` and `completed_at = null`.
     */
    suspend fun toggleTaskCompletion(
        taskId: Long,
        isCompleted: Boolean,
        completedDate: String = todayIso()
    ) {
        val newStatus = if (isCompleted) TaskStatus.MASTERED else TaskStatus.NOT_STARTED
        val newCompletedAt = if (isCompleted) completedDate else null
        studyDao.updateTaskCompletion(
            taskId = taskId,
            status = newStatus,
            completedAt = newCompletedAt
        )
    }

    // -------------------------------------------------------------------------
    // Starter Template (First-Launch Setup Gate)
    // -------------------------------------------------------------------------

    /**
     * Inserts sample Domains and Tasks so first-time users can immediately
     * explore progress bars and all 4 calendar intensity levels.
     * No-op if the database already contains at least one domain.
     */
    suspend fun loadStarterTemplate(today: LocalDate = LocalDate.now()) {
        if (hasDomains()) return

        val todayStr = today.toString()
        val dMinus1 = today.minusDays(1).toString()
        val dMinus2 = today.minusDays(2).toString()
        val dMinus3 = today.minusDays(3).toString()
        val dMinus4 = today.minusDays(4).toString()

        val dsaId = studyDao.insertDomain(
            DomainEntity(
                name = "Data Structures",
                colorHex = "#3B82F6",
                createdAt = todayStr
            )
        )
        val systemDesignId = studyDao.insertDomain(
            DomainEntity(
                name = "System Design",
                colorHex = "#8B5CF6",
                createdAt = todayStr
            )
        )
        val readingId = studyDao.insertDomain(
            DomainEntity(
                name = "Daily Reading",
                colorHex = "#10B981",
                createdAt = todayStr
            )
        )

        val starterTasks = listOf(
            // Data Structures (5 tasks: 3 mastered, 2 upcoming)
            TaskEntity(
                domainId = dsaId,
                title = "Arrays & Sliding Window",
                status = TaskStatus.MASTERED,
                completedAt = dMinus4
            ),
            TaskEntity(
                domainId = dsaId,
                title = "Linked Lists & Two Pointers",
                status = TaskStatus.MASTERED,
                completedAt = dMinus3
            ),
            TaskEntity(
                domainId = dsaId,
                title = "Binary Tree Traversals",
                status = TaskStatus.MASTERED,
                completedAt = todayStr
            ),
            TaskEntity(
                domainId = dsaId,
                title = "Graph BFS & DFS Practice",
                status = TaskStatus.NOT_STARTED,
                deadline = today.plusDays(3).toString()
            ),
            TaskEntity(
                domainId = dsaId,
                title = "Dynamic Programming Basics",
                status = TaskStatus.NOT_STARTED,
                deadline = today.plusDays(7).toString()
            ),
            // System Design (5 tasks: 3 mastered, 2 upcoming)
            TaskEntity(
                domainId = systemDesignId,
                title = "Load Balancing Fundamentals",
                status = TaskStatus.MASTERED,
                completedAt = dMinus3
            ),
            TaskEntity(
                domainId = systemDesignId,
                title = "Caching Strategies (LRU/LFU)",
                status = TaskStatus.MASTERED,
                completedAt = dMinus2
            ),
            TaskEntity(
                domainId = systemDesignId,
                title = "Database Indexing & Sharding",
                status = TaskStatus.MASTERED,
                completedAt = dMinus1
            ),
            TaskEntity(
                domainId = systemDesignId,
                title = "Message Queues Overview",
                status = TaskStatus.NOT_STARTED,
                deadline = today.plusDays(4).toString()
            ),
            TaskEntity(
                domainId = systemDesignId,
                title = "Design a Rate Limiter",
                status = TaskStatus.NOT_STARTED,
                deadline = today.plusDays(8).toString()
            ),
            // Daily Reading (6 tasks: 6 mastered — demonstrates Level 1, 2, 3, and 4+ days)
            TaskEntity(
                domainId = readingId,
                title = "Read Chapter 1 summary notes",
                status = TaskStatus.MASTERED,
                completedAt = dMinus3
            ),
            TaskEntity(
                domainId = readingId,
                title = "Highlight key concepts from article",
                status = TaskStatus.MASTERED,
                completedAt = dMinus2
            ),
            TaskEntity(
                domainId = readingId,
                title = "Write 3 takeaway bullets",
                status = TaskStatus.MASTERED,
                completedAt = dMinus2
            ),
            TaskEntity(
                domainId = readingId,
                title = "Review flashcard deck",
                status = TaskStatus.MASTERED,
                completedAt = dMinus2
            ),
            TaskEntity(
                domainId = readingId,
                title = "Read 20 pages of study guide",
                status = TaskStatus.MASTERED,
                completedAt = dMinus1
            ),
            TaskEntity(
                domainId = readingId,
                title = "Skim architecture case study",
                status = TaskStatus.MASTERED,
                completedAt = todayStr
            )
        )

        studyDao.insertTasks(starterTasks)
    }

    companion object {
        fun todayIso(): String = LocalDate.now().toString()
    }
}
