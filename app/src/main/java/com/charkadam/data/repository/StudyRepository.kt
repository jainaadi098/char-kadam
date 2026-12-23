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

    /**
     * Inserts multiple task titles into a single domain as separate [TaskEntity] rows.
     */
    suspend fun addTasksBulk(
        domainId: Long,
        titles: List<String>
    ): List<Long> {
        val cleanedTasks = titles
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { title ->
                TaskEntity(
                    domainId = domainId,
                    title = title,
                    status = TaskStatus.NOT_STARTED
                )
            }
        if (cleanedTasks.isEmpty()) return emptyList()
        return studyDao.insertTasks(cleanedTasks)
    }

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
    // Starter Roadmap (First-Launch Setup Gate: 6 Domains × 20 Tasks = 120)
    // -------------------------------------------------------------------------

    /**
     * Inserts the pre-loaded 6-domain starter roadmap (120 separate [TaskEntity] rows).
     * No-op if the database already contains at least one domain.
     */
    suspend fun loadStarterTemplate(today: LocalDate = LocalDate.now()) {
        if (hasDomains()) return

        val todayStr = today.toString()

        STARTER_ROADMAP.forEach { domainSpec ->
            val domainId = studyDao.insertDomain(
                DomainEntity(
                    name = domainSpec.name,
                    colorHex = domainSpec.colorHex,
                    createdAt = todayStr
                )
            )
            val tasks = domainSpec.tasks.map { title ->
                TaskEntity(
                    domainId = domainId,
                    title = title,
                    status = TaskStatus.NOT_STARTED
                )
            }
            studyDao.insertTasks(tasks)
        }
    }

    private data class StarterDomainSpec(
        val name: String,
        val colorHex: String,
        val tasks: List<String>
    )

    companion object {
        fun todayIso(): String = LocalDate.now().toString()

        private val STARTER_ROADMAP: List<StarterDomainSpec> = listOf(
            StarterDomainSpec(
                name = "01 DSA",
                colorHex = "#F97316",
                tasks = listOf(
                    "Arrays",
                    "Strings",
                    "Hashing",
                    "Two Pointers",
                    "Sliding Window",
                    "Binary Search",
                    "Recursion",
                    "Backtracking",
                    "Linked Lists",
                    "Stacks & Queues",
                    "Heaps / Priority Queue",
                    "Binary Trees",
                    "Binary Search Trees",
                    "Tries",
                    "Graphs: BFS & DFS",
                    "Topological Sort",
                    "Dijkstra's Shortest Path",
                    "Union-Find",
                    "Dynamic Programming",
                    "Greedy"
                )
            ),
            StarterDomainSpec(
                name = "02 System Design",
                colorHex = "#3B82F6",
                tasks = listOf(
                    "Vertical vs Horizontal Scaling",
                    "Load Balancing",
                    "Caching",
                    "CDN",
                    "Database Sharding",
                    "Replication",
                    "CAP Theorem",
                    "Consistency Models",
                    "Consistent Hashing",
                    "Message Queues",
                    "Rate Limiting",
                    "API Gateway",
                    "Monolith vs Microservices",
                    "SQL vs NoSQL",
                    "Indexing",
                    "Forward & Reverse Proxy",
                    "Heartbeats & Health Checks",
                    "Idempotency",
                    "Bloom Filters",
                    "Distributed Transactions"
                )
            ),
            StarterDomainSpec(
                name = "03 SQL",
                colorHex = "#10B981",
                tasks = listOf(
                    "SELECT",
                    "WHERE",
                    "ORDER BY",
                    "GROUP BY",
                    "HAVING",
                    "DISTINCT",
                    "LIMIT / OFFSET",
                    "INNER JOIN",
                    "LEFT JOIN",
                    "COUNT · SUM · AVG",
                    "CASE WHEN",
                    "WITH (CTE)",
                    "ROW_NUMBER() OVER",
                    "INSERT INTO",
                    "UPDATE",
                    "DELETE",
                    "CREATE TABLE",
                    "ALTER TABLE",
                    "CREATE INDEX",
                    "DROP TABLE"
                )
            ),
            StarterDomainSpec(
                name = "04 APIs",
                colorHex = "#8B5CF6",
                tasks = listOf(
                    "What is an API",
                    "REST",
                    "HTTP Methods",
                    "Status Codes",
                    "Request & Response",
                    "Headers",
                    "JSON",
                    "Endpoints & Resources",
                    "Query & Path Params",
                    "API Keys",
                    "OAuth 2.0 & JWT",
                    "Rate Limiting",
                    "Pagination",
                    "Versioning",
                    "Idempotency",
                    "CORS",
                    "GraphQL",
                    "gRPC",
                    "Webhooks",
                    "OpenAPI Docs"
                )
            ),
            StarterDomainSpec(
                name = "06 Computer Networks",
                colorHex = "#06B6D4",
                tasks = listOf(
                    "OSI Model",
                    "TCP/IP Model",
                    "IP Addressing",
                    "Subnetting & CIDR",
                    "MAC Address & ARP",
                    "DNS",
                    "DHCP",
                    "TCP vs UDP",
                    "3-Way Handshake",
                    "Ports & Sockets",
                    "HTTP & HTTPS",
                    "TLS / SSL",
                    "NAT",
                    "Routing",
                    "Switches vs Routers",
                    "Firewalls",
                    "Proxies & VPN",
                    "Load Balancers",
                    "Latency",
                    "Bandwidth & Throughput"
                )
            ),
            StarterDomainSpec(
                name = "07 Linux",
                colorHex = "#EAB308",
                tasks = listOf(
                    "File System Hierarchy",
                    "ls · cd · pwd",
                    "cp · mv · rm",
                    "mkdir · touch",
                    "cat · less · head · tail",
                    "Permissions (chmod)",
                    "Ownership (chown)",
                    "Users & Groups",
                    "grep",
                    "find",
                    "Pipes & Redirection",
                    "Processes (ps · top)",
                    "kill & Signals",
                    "Package Managers",
                    "Environment Variables",
                    "Bash Scripting",
                    "cron Jobs",
                    "SSH",
                    "curl · ping · netstat",
                    "systemd & Services"
                )
            )
        )
    }
}
