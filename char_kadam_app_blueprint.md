# Char Kadam — App Blueprint (`spec.md`)

## 1. Product Identity & Core Rules
* **App Name:** Char Kadam (Home screen label: `Char Kadam`)
* **Play Store Title:** `Char Kadam: Offline Study Tracker`
* **Tagline:** *"Har roz, thoda aage."* / *"4 Steps a Day to Mastery."*
* **Platform:** Android Mobile App (Local-only, zero cloud dependency)
* **Core Concept (The 4 Pillars):**
  1. **Plan:** Create custom Domains (subjects/skills).
  2. **Focus:** Add specific Tasks with optional deadlines.
  3. **Track:** Check off tasks to update live Domain progress bars.
  4. **Consistency:** Build daily streaks visualized on a 4-level calendar grid.
* **Constraints:**
  * **100% Offline:** No login, no backend server, no internet permissions required.
  * **Fully Dynamic:** Zero hardcoded subjects. Users can add, rename, or delete any number of Domains and Tasks anytime.

---

## 2. Tech Stack (Android)
* **Language:** Kotlin
* **UI:** Jetpack Compose + Material 3
* **Local DB:** Room (SQLite abstraction layer)
* **Architecture:** MVVM (Model–View–ViewModel) with Kotlin Coroutines & `Flow`
* **Navigation:** Jetpack Navigation Compose (Bottom Nav: *Dashboard*, *Calendar*, *Manage*)

---

## 3. Database Schema (Room / SQLite)
Two relational tables with `ON DELETE CASCADE` so deleting a Domain automatically removes its linked Tasks.

```sql
-- Table 1: Domains (Dynamic parent categories)
CREATE TABLE domains (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    color_hex TEXT DEFAULT '#3B82F6',
    created_at TEXT NOT NULL          -- Format: YYYY-MM-DD
);

-- Table 2: Tasks (Sub-items inside a Domain)
CREATE TABLE tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    domain_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    status TEXT DEFAULT 'NOT_STARTED', -- 'NOT_STARTED' | 'IN_PROGRESS' | 'MASTERED'
    deadline TEXT,                     -- Optional: YYYY-MM-DD
    completed_at TEXT,                 -- Nullable: set to YYYY-MM-DD when marked done
    FOREIGN KEY (domain_id) REFERENCES domains(id) ON DELETE CASCADE
);
```

### Core Queries (DAO Layer)
* **Live Domain Progress:** Calculate completion dynamically—never store a hardcoded percentage.
  ```sql
  SELECT d.id, d.name, d.color_hex,
         COUNT(t.id) AS total_tasks,
         COALESCE(SUM(CASE WHEN t.status = 'MASTERED' THEN 1 ELSE 0 END), 0) AS completed_tasks
  FROM domains d
  LEFT JOIN tasks t ON d.id = t.domain_id
  GROUP BY d.id
  ORDER BY d.id ASC;
  ```
* **Calendar Intensity Dates (4-Level Char Kadam Grid for visible month):**
  ```sql
  SELECT completed_at, COUNT(id) AS task_count
  FROM tasks
  WHERE completed_at LIKE :yearMonth || '-%' -- e.g., '2026-12-%'
  GROUP BY completed_at;
  ```
  *UI Mapping:* `0` = blank, `1` = Level 1 (light), `2` = Level 2 (medium), `3` = Level 3 (bright), `4+` = Level 4 (full glow / *Char Kadam complete*).
* **Tasks Completed on Selected Date:**
  ```sql
  SELECT t.id, t.title, d.name AS domain_name, d.color_hex
  FROM tasks t
  JOIN domains d ON t.domain_id = d.id
  WHERE t.completed_at = :selectedDate
  ORDER BY t.id ASC;
  ```

---

## 4. Screen Map & UI Flow
1. **First-Launch Setup Gate (shown only if `domains` table is empty):**
   * **Start Fresh:** Opens directly to empty Dashboard with a prompt to add the first Domain.
   * **Load Starter Template:** Inserts sample Domains and Tasks so the user can explore immediately.
2. **Dashboard Tab (Main View):**
   * **Top Header:** Today's date and daily **4-step counter** (e.g., `2 / 4 Kadam Aaj`).
   * **Domain Accordion Cards:** Expandable/collapsible cards for each Domain.
     * *Closed state:* Domain color bar + Name + Task Count (`4/10`) + Linear Progress Bar.
     * *Expanded state:* List of Tasks with a checkbox, title, and optional deadline badge.
   * Checking a task sets `status = 'MASTERED'` and `completed_at = today`; unchecking resets `status = 'NOT_STARTED'` and `completed_at = NULL`.
3. **Calendar Tab (Char Kadam History Grid):**
   * Monthly calendar grid where each day cell is shaded across **4 intensity levels** based on completed task count (`1`, `2`, `3`, `4+`).
   * Days with 0 completed tasks remain blank.
   * Tapping any highlighted date opens a bottom sheet listing the exact tasks completed that day.
4. **Manage Tab / Modal (CRUD Control):**
   * **Domains:** Add new, rename, change color, or delete (with confirmation dialog warning that linked tasks will be deleted).
   * **Tasks:** Add to any domain, edit title/deadline, move to another domain, or delete.

---

## 5. Vibe Coding Build Order (4 Gated Phases)
Feed these one phase at a time to your AI coding tool:

1. **Gate 1 — Data Layer *(Completed)*:**
   > "Implement the Room database, `DomainEntity`, `TaskEntity`, `StudyDao` with the three core queries (including the `task_count` group-by query for the 4-level calendar grid), and `StudyRepository` using Kotlin Coroutines and Flow. Do not build UI yet."
2. **Gate 2 — ViewModel & Logic:**
   > "Create `StudyViewModel` exposing StateFlows for domains with live progress, monthly calendar date-to-count map (for 4 intensity levels), and tasks for a tapped date. Include functions for add/edit/delete Domain, add/edit/delete Task, and toggle Task completion."
3. **Gate 3 — UI Screens:**
   > "Build Jetpack Compose screens for Char Kadam: Dashboard (collapsible Domain accordions with progress bars), Manage modal (CRUD forms for Domains and Tasks), and Calendar Grid (monthly grid with 4-level intensity shading for 1, 2, 3, and 4+ completed tasks plus a tap-to-view bottom sheet)."
4. **Gate 4 — Onboarding & Polish:**
   > "Add the first-launch check: if the database has 0 domains, show the Start Fresh / Load Template setup screen. Verify offline persistence by restarting the app and confirming tasks and calendar shading remain."