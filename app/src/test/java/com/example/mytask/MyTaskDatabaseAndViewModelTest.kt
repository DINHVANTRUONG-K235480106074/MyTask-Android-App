package com.example.mytask

import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.mytask.data.local.TaskDatabase
import com.example.mytask.data.local.TaskPriority
import com.example.mytask.data.repository.TaskRepository
import com.example.mytask.util.DateUtils
import com.example.mytask.viewmodel.EmptyStateType
import com.example.mytask.viewmodel.TaskFilter
import com.example.mytask.viewmodel.TaskViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MyTaskDatabaseAndViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var database: TaskDatabase
    private lateinit var repository: TaskRepository
    private lateinit var viewModel: TaskViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(testDispatcher.asExecutor())
            .setTransactionExecutor(testDispatcher.asExecutor())
            .build()
        repository = TaskRepository(database.taskDao())
        viewModel = TaskViewModel(repository)
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `manifest does not request internet permission`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val permissions = packageInfo.requestedPermissions?.toList().orEmpty()
        assertFalse(
            "App must not declare android.permission.INTERNET",
            permissions.contains(android.Manifest.permission.INTERNET)
        )
    }

    @Test
    fun `initial state is empty with zero progress`() = runTest {
        val collectJob = launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) {
            viewModel.homeUiState.collect {}
        }
        advanceUntilIdle()
        val state = viewModel.homeUiState.first { !it.isLoading }

        assertTrue(state.tasks.isEmpty())
        assertEquals(EmptyStateType.NO_TASKS, state.emptyStateType)
        assertEquals(0, state.stats.totalTasks)
        assertEquals(0, state.stats.completedTasks)
        assertEquals(0, state.stats.completionPercentage)
        assertEquals(0f, state.stats.progress, 0.0001f)

        collectJob.cancel()
    }

    @Test
    fun `add task validates empty and whitespace title`() = runTest {
        var savedCount = 0

        viewModel.prepareAddTask()
        viewModel.onFormTitleChange("")
        viewModel.onSaveTask { savedCount++ }
        advanceUntilIdle()
        assertEquals(0, savedCount)
        assertNotNull(viewModel.formState.value.titleErrorResId)

        viewModel.onFormTitleChange("     ")
        viewModel.onSaveTask { savedCount++ }
        advanceUntilIdle()
        assertEquals(0, savedCount)
        assertNotNull(viewModel.formState.value.titleErrorResId)

        val stored = repository.observeAllTasks().first()
        assertTrue(stored.isEmpty())
    }

    @Test
    fun `add edit toggle filter search and delete task end to end`() = runTest {
        val collectJob = launch { viewModel.homeUiState.collect {} }
        advanceUntilIdle()

        // 1. Add first task with due date and HIGH priority
        val targetDate = LocalDate.of(2026, 12, 30)
        val localDueMillis = DateUtils.localDateToStartOfDayMillis(targetDate)
        var saved = false
        viewModel.prepareAddTask()
        viewModel.onFormTitleChange("  Hoàn thành bài tập Android  ")
        viewModel.onFormDescriptionChange("Xây dựng ứng dụng MyTask")
        viewModel.onFormDueDateChange(localDueMillis)
        viewModel.onFormPriorityChange(TaskPriority.HIGH)
        viewModel.onSaveTask { saved = true }
        advanceUntilIdle()

        assertTrue(saved)
        val afterFirst = viewModel.homeUiState.first { it.stats.totalTasks == 1 }
        val firstTask = afterFirst.tasks.first()
        assertEquals("Hoàn thành bài tập Android", firstTask.title)
        assertEquals("HIGH", firstTask.priority)
        assertEquals("30/12/2026", DateUtils.formatDueDate(firstTask.dueDate!!))

        // 2. Add second task
        viewModel.prepareAddTask()
        viewModel.onFormTitleChange("Ôn tập Kotlin Coroutines")
        viewModel.onFormPriorityChange(TaskPriority.LOW)
        viewModel.onSaveTask {}
        advanceUntilIdle()

        assertEquals(2, viewModel.homeUiState.first { it.stats.totalTasks == 2 }.stats.totalTasks)

        // 3. Toggle first task completed
        viewModel.onToggleTaskCompleted(firstTask)
        advanceUntilIdle()

        val afterToggle = viewModel.homeUiState.first { it.stats.completedTasks == 1 }
        assertEquals(1, afterToggle.stats.completedTasks)
        assertEquals(1, afterToggle.stats.pendingTasks)
        assertEquals(50, afterToggle.stats.completionPercentage)
        // Completed task should move to bottom
        assertFalse(afterToggle.tasks.first().isCompleted)
        assertTrue(afterToggle.tasks.last().isCompleted)

        // 4. Filter PENDING
        viewModel.onFilterSelected(TaskFilter.PENDING)
        advanceUntilIdle()
        val pendingState = viewModel.homeUiState.first {
            it.selectedFilter == TaskFilter.PENDING && it.tasks.size == 1
        }
        assertEquals("Ôn tập Kotlin Coroutines", pendingState.tasks.first().title)

        // 5. Filter COMPLETED
        viewModel.onFilterSelected(TaskFilter.COMPLETED)
        advanceUntilIdle()
        val completedState = viewModel.homeUiState.first {
            it.selectedFilter == TaskFilter.COMPLETED && it.tasks.size == 1
        }
        assertEquals("Hoàn thành bài tập Android", completedState.tasks.first().title)

        // 6. Search combined with filter (case-insensitive)
        viewModel.onSearchQueryChange("coroutines")
        advanceUntilIdle()
        val mismatchSearch = viewModel.homeUiState.first {
            it.searchQuery == "coroutines" && it.tasks.isEmpty()
        }
        assertEquals(EmptyStateType.NO_MATCH_SEARCH, mismatchSearch.emptyStateType)

        viewModel.onFilterSelected(TaskFilter.ALL)
        advanceUntilIdle()
        val matchedSearch = viewModel.homeUiState.first {
            it.selectedFilter == TaskFilter.ALL && it.tasks.size == 1
        }
        assertEquals("Ôn tập Kotlin Coroutines", matchedSearch.tasks.first().title)

        viewModel.onClearSearch()
        advanceUntilIdle()
        assertEquals(2, viewModel.homeUiState.first { it.tasks.size == 2 }.tasks.size)

        // 7. Edit first task preserves createdAt and isCompleted
        val originalCreatedAt = firstTask.createdAt
        viewModel.loadTaskForEdit(firstTask.id)
        advanceUntilIdle()
        viewModel.onFormTitleChange("Hoàn thành đồ án MyTask")
        viewModel.onFormPriorityChange(TaskPriority.MEDIUM)
        viewModel.onSaveTask {}
        advanceUntilIdle()

        val updated = repository.getTaskById(firstTask.id)
        assertNotNull(updated)
        assertEquals("Hoàn thành đồ án MyTask", updated!!.title)
        assertEquals("MEDIUM", updated.priority)
        assertEquals(originalCreatedAt, updated.createdAt)
        assertTrue(updated.isCompleted)

        // 8. Cancel delete keeps data intact
        viewModel.onRequestDeleteTask(updated)
        advanceUntilIdle()
        assertNotNull(viewModel.homeUiState.value.taskPendingDelete)
        viewModel.onCancelDeleteTask()
        advanceUntilIdle()
        assertNull(viewModel.homeUiState.value.taskPendingDelete)
        assertEquals(2, viewModel.homeUiState.value.stats.totalTasks)

        // 9. Confirm delete removes only target task
        viewModel.onRequestDeleteTask(updated)
        viewModel.onConfirmDeleteTask()
        advanceUntilIdle()
        assertEquals(1, viewModel.homeUiState.first { it.stats.totalTasks == 1 }.stats.totalTasks)
        assertNull(repository.getTaskById(firstTask.id))

        collectJob.cancel()
    }

    @Test
    fun `double save tap prevents duplicate records`() = runTest {
        viewModel.prepareAddTask()
        viewModel.onFormTitleChange("Không tạo trùng")

        var callbackCount = 0
        viewModel.onSaveTask { callbackCount++ }
        viewModel.onSaveTask { callbackCount++ }
        advanceUntilIdle()

        val all = repository.observeAllTasks().first()
        assertEquals(1, all.size)
        assertEquals(1, callbackCount)
    }

    @Test
    fun `vietnamese header date and utc picker round trip`() {
        val sampleDate = LocalDate.of(2026, 12, 29)
        assertEquals("Thứ Ba, 29/12/2026", DateUtils.formatVietnameseHeaderDate(sampleDate))

        val zone = ZoneId.of("Asia/Ho_Chi_Minh")
        val utcMillis = DateUtils.todayStartOfDayUtcMillis(sampleDate)
        val localMillis = DateUtils.utcDatePickerMillisToLocalEpochMillis(utcMillis, zone)
        assertEquals("29/12/2026", DateUtils.formatDueDate(localMillis, zone))
        val backToUtc = DateUtils.localEpochMillisToUtcDatePickerMillis(localMillis, zone)
        assertEquals(utcMillis, backToUtc)
    }

    @Test
    fun `file backed room database persists tasks after close and reopen`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "mytask_persistence_check.db"
        context.deleteDatabase(dbName)

        val db1 = Room.databaseBuilder(context, TaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val insertedId = db1.taskDao().insertTask(
            com.example.mytask.data.local.TaskEntity(
                title = "Lưu bền vững",
                description = "Kiểm tra SQLite trên thiết bị",
                priority = TaskPriority.HIGH.code,
                isCompleted = false,
                createdAt = 1_700_000_000_000L
            )
        )
        db1.close()

        val db2 = Room.databaseBuilder(context, TaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val loaded = db2.taskDao().getTaskById(insertedId)
        db2.close()
        context.deleteDatabase(dbName)

        assertNotNull(loaded)
        assertEquals("Lưu bền vững", loaded!!.title)
        assertEquals("Kiểm tra SQLite trên thiết bị", loaded.description)
        assertEquals("HIGH", loaded.priority)
        assertEquals(1_700_000_000_000L, loaded.createdAt)
    }

    @Test
    fun `forceReload edit resets unsaved changes and missing id sets taskNotFound`() = runTest {
        val taskId = repository.insertTask(
            title = "Bản gốc",
            description = "Nội dung gốc",
            dueDate = null,
            priority = TaskPriority.MEDIUM
        )
        viewModel.loadTaskForEdit(taskId, forceReload = true)
        advanceUntilIdle()
        assertEquals("Bản gốc", viewModel.formState.value.title)

        // Simulate user typing unsaved edit and pressing Back
        viewModel.onFormTitleChange("Chỉnh sửa chưa lưu")
        // Re-open Edit from Home with forceReload = true
        viewModel.loadTaskForEdit(taskId, forceReload = true)
        advanceUntilIdle()
        assertEquals("Bản gốc", viewModel.formState.value.title)

        // Missing task ID should set taskNotFound without crashing
        viewModel.loadTaskForEdit(999_999L, forceReload = true)
        advanceUntilIdle()
        assertTrue(viewModel.formState.value.taskNotFound)
        assertFalse(viewModel.formState.value.isLoadingTask)
    }

    @Test
    fun `overlong title and description are rejected without saving`() = runTest {
        viewModel.prepareAddTask()
        viewModel.onFormTitleChange("a".repeat(151))
        viewModel.onFormDescriptionChange("b".repeat(1001))
        var saved = false
        viewModel.onSaveTask { saved = true }
        advanceUntilIdle()

        assertFalse(saved)
        assertNotNull(viewModel.formState.value.titleErrorResId)
        assertNotNull(viewModel.formState.value.descriptionErrorResId)
        assertTrue(repository.observeAllTasks().first().isEmpty())
    }
}
