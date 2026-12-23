package com.charkadam.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.charkadam.data.local.entity.DomainEntity
import com.charkadam.data.local.entity.TaskEntity
import com.charkadam.data.local.model.CalendarDayCount
import com.charkadam.data.local.model.CompletedTaskItem
import com.charkadam.data.local.model.DomainProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // -------------------------------------------------------------------------
    // Core Queries (from spec)
    // -------------------------------------------------------------------------

    /**
     * Live Domain Progress: dynamically computes total and mastered tasks per domain.
     */
    @Query(
        """
        SELECT d.id, d.name, d.color_hex,
               COUNT(t.id) AS total_tasks,
               COALESCE(SUM(CASE WHEN t.status = 'MASTERED' THEN 1 ELSE 0 END), 0) AS completed_tasks
        FROM domains d
        LEFT JOIN tasks t ON d.id = t.domain_id
        GROUP BY d.id
        ORDER BY d.id ASC
        """
    )
    fun observeDomainProgress(): Flow<List<DomainProgress>>

    /**
     * Calendar Intensity Dates (4-Level Char Kadam Grid for visible month).
     * @param yearMonth Month prefix in `YYYY-MM` format (e.g., "2026-12").
     */
    @Query(
        """
        SELECT completed_at, COUNT(id) AS task_count
        FROM tasks
        WHERE completed_at LIKE :yearMonth || '-%'
        GROUP BY completed_at
        """
    )
    fun observeCalendarIntensity(yearMonth: String): Flow<List<CalendarDayCount>>

    /**
     * Tasks completed on a specific date.
     * @param selectedDate Date in `YYYY-MM-DD` format.
     */
    @Query(
        """
        SELECT t.id, t.title, d.name AS domain_name, d.color_hex
        FROM tasks t
        JOIN domains d ON t.domain_id = d.id
        WHERE t.completed_at = :selectedDate
        ORDER BY t.id ASC
        """
    )
    fun observeCompletedTasksForDate(selectedDate: String): Flow<List<CompletedTaskItem>>

    // -------------------------------------------------------------------------
    // Domain Queries & CRUD
    // -------------------------------------------------------------------------

    @Query("SELECT * FROM domains ORDER BY id ASC")
    fun observeAllDomains(): Flow<List<DomainEntity>>

    @Query("SELECT COUNT(*) FROM domains")
    fun observeDomainCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM domains")
    suspend fun getDomainCount(): Int

    @Query("SELECT * FROM domains WHERE id = :domainId LIMIT 1")
    suspend fun getDomainById(domainId: Long): DomainEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDomain(domain: DomainEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDomains(domains: List<DomainEntity>): List<Long>

    @Update
    suspend fun updateDomain(domain: DomainEntity)

    @Delete
    suspend fun deleteDomain(domain: DomainEntity)

    @Query("DELETE FROM domains WHERE id = :domainId")
    suspend fun deleteDomainById(domainId: Long)

    // -------------------------------------------------------------------------
    // Task Queries & CRUD
    // -------------------------------------------------------------------------

    @Query("SELECT * FROM tasks ORDER BY id ASC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE domain_id = :domainId ORDER BY id ASC")
    fun observeTasksByDomain(domainId: Long): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(id) FROM tasks WHERE completed_at = :date")
    fun observeCompletedCountForDate(date: String): Flow<Int>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>): List<Long>

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("UPDATE tasks SET status = :status, completed_at = :completedAt WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: Long, status: String, completedAt: String?)

    @Query("UPDATE tasks SET domain_id = :newDomainId WHERE id = :taskId")
    suspend fun moveTaskToDomain(taskId: Long, newDomainId: Long)
}
