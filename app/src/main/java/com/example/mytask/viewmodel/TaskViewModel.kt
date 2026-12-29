package com.example.mytask.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.mytask.data.local.TaskEntity
import com.example.mytask.data.local.TaskPriority
import com.example.mytask.data.repository.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

const val MAX_TITLE_LENGTH = 150
const val MAX_DESCRIPTION_LENGTH = 1000

enum class TaskFilter {
    ALL,
    PENDING,
    COMPLETED
}

enum class EmptyStateType {
    NONE,
    NO_TASKS,
    NO_MATCH_FILTER,
    NO_MATCH_SEARCH
}

data class TaskStats(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val completionPercentage: Int = 0,
    val progress: Float = 0f
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val allTasksCount: Int = 0,
    val tasks: List<TaskEntity> = emptyList(),
    val stats: TaskStats = TaskStats(),
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val searchQuery: String = "",
    val emptyStateType: EmptyStateType = EmptyStateType.NONE,
    val taskPendingDelete: TaskEntity? = null
)

data class TaskFormUiState(
    val editingTaskId: Long? = null,
    val title: String = "",
    val description: String = "",
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isLoadingTask: Boolean = false,
    val taskNotFound: Boolean = false,
    val isSaving: Boolean = false,
    @StringRes val titleErrorResId: Int? = null,
    @StringRes val descriptionErrorResId: Int? = null,
    @StringRes val formErrorResId: Int? = null
) {
    val isEditMode: Boolean get() = editingTaskId != null
}

sealed interface TaskUiEvent {
    data class ShowSnackbar(
        @StringRes val messageResId: Int,
        val isError: Boolean = false
    ) : TaskUiEvent
}

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _taskPendingDelete = MutableStateFlow<TaskEntity?>(null)

    private val _formState = MutableStateFlow(TaskFormUiState())
    val formState: StateFlow<TaskFormUiState> = _formState.asStateFlow()

    private val _uiEvents = Channel<TaskUiEvent>(Channel.BUFFERED)
    val uiEvents: Flow<TaskUiEvent> = _uiEvents.receiveAsFlow()

    private val allTasksFlow: Flow<List<TaskEntity>> = repository.observeAllTasks()
        .catch {
            emit(emptyList())
            _uiEvents.trySend(
                TaskUiEvent.ShowSnackbar(
                    messageResId = R.string.error_save_failed,
                    isError = true
                )
            )
        }

    val homeUiState: StateFlow<HomeUiState> = combine(
        allTasksFlow,
        _selectedFilter,
        _searchQuery,
        _taskPendingDelete
    ) { allTasks, filter, query, pendingDelete ->
        val stats = calculateStats(allTasks)
        val trimmedQuery = query.trim()

        val filteredTasks = allTasks
            .asSequence()
            .filter { task ->
                when (filter) {
                    TaskFilter.ALL -> true
                    TaskFilter.PENDING -> !task.isCompleted
                    TaskFilter.COMPLETED -> task.isCompleted
                }
            }
            .filter { task ->
                if (trimmedQuery.isEmpty()) {
                    true
                } else {
                    task.title.contains(trimmedQuery, ignoreCase = true)
                }
            }
            .sortedWith(
                compareBy<TaskEntity>(
                    { it.isCompleted },
                    { -it.createdAt },
                    { -it.id }
                )
            )
            .toList()

        val emptyState = when {
            allTasks.isEmpty() -> EmptyStateType.NO_TASKS
            filteredTasks.isEmpty() && trimmedQuery.isNotEmpty() -> EmptyStateType.NO_MATCH_SEARCH
            filteredTasks.isEmpty() -> EmptyStateType.NO_MATCH_FILTER
            else -> EmptyStateType.NONE
        }

        HomeUiState(
            isLoading = false,
            allTasksCount = allTasks.size,
            tasks = filteredTasks,
            stats = stats,
            selectedFilter = filter,
            searchQuery = query,
            emptyStateType = emptyState,
            taskPendingDelete = pendingDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onClearSearch() {
        _searchQuery.value = ""
    }

    fun onFilterSelected(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

    fun onToggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            runCatching {
                repository.updateTaskCompletion(task.id, !task.isCompleted)
            }.onFailure {
                _uiEvents.trySend(
                    TaskUiEvent.ShowSnackbar(
                        messageResId = R.string.error_update_status_failed,
                        isError = true
                    )
                )
            }
        }
    }

    fun onRequestDeleteTask(task: TaskEntity) {
        _taskPendingDelete.value = task
    }

    fun onCancelDeleteTask() {
        _taskPendingDelete.value = null
    }

    fun onConfirmDeleteTask() {
        val target = _taskPendingDelete.value ?: return
        _taskPendingDelete.value = null
        viewModelScope.launch {
            runCatching {
                repository.deleteTaskById(target.id)
            }.onSuccess { deletedRows ->
                if (deletedRows > 0) {
                    _uiEvents.trySend(TaskUiEvent.ShowSnackbar(R.string.msg_task_deleted))
                } else {
                    _uiEvents.trySend(
                        TaskUiEvent.ShowSnackbar(
                            messageResId = R.string.error_delete_failed,
                            isError = true
                        )
                    )
                }
            }.onFailure {
                _uiEvents.trySend(
                    TaskUiEvent.ShowSnackbar(
                        messageResId = R.string.error_delete_failed,
                        isError = true
                    )
                )
            }
        }
    }

    fun prepareAddTask() {
        _formState.value = TaskFormUiState()
    }

    fun loadTaskForEdit(taskId: Long, forceReload: Boolean = false) {
        val current = _formState.value
        if (!forceReload &&
            current.editingTaskId == taskId &&
            !current.taskNotFound &&
            !current.isLoadingTask
        ) {
            return
        }
        _formState.value = TaskFormUiState(
            editingTaskId = taskId,
            isLoadingTask = true
        )
        viewModelScope.launch {
            runCatching {
                repository.getTaskById(taskId)
            }.onSuccess { task ->
                if (task == null) {
                    _formState.value = TaskFormUiState(
                        editingTaskId = taskId,
                        isLoadingTask = false,
                        taskNotFound = true
                    )
                } else {
                    _formState.value = TaskFormUiState(
                        editingTaskId = task.id,
                        title = task.title,
                        description = task.description,
                        dueDate = task.dueDate,
                        priority = TaskPriority.fromCode(task.priority),
                        isLoadingTask = false,
                        taskNotFound = false
                    )
                }
            }.onFailure {
                _formState.value = TaskFormUiState(
                    editingTaskId = taskId,
                    isLoadingTask = false,
                    taskNotFound = true
                )
            }
        }
    }

    fun onFormTitleChange(value: String) {
        _formState.update { state ->
            state.copy(
                title = value,
                titleErrorResId = if (value.length > MAX_TITLE_LENGTH) {
                    R.string.error_title_too_long
                } else {
                    null
                },
                formErrorResId = null
            )
        }
    }

    fun onFormDescriptionChange(value: String) {
        _formState.update { state ->
            state.copy(
                description = value,
                descriptionErrorResId = if (value.length > MAX_DESCRIPTION_LENGTH) {
                    R.string.error_description_too_long
                } else {
                    null
                },
                formErrorResId = null
            )
        }
    }

    fun onFormDueDateChange(dueDateMillis: Long?) {
        _formState.update { it.copy(dueDate = dueDateMillis, formErrorResId = null) }
    }

    fun onFormPriorityChange(priority: TaskPriority) {
        _formState.update { it.copy(priority = priority, formErrorResId = null) }
    }

    fun onSaveTask(onSavedSuccess: () -> Unit) {
        var canStartSave = false
        var snapshot = TaskFormUiState()
        var trimmedTitle = ""
        var trimmedDescription = ""

        _formState.update { current ->
            if (current.isSaving || current.isLoadingTask || current.taskNotFound) {
                return@update current
            }
            trimmedTitle = current.title.trim()
            trimmedDescription = current.description.trim()

            val titleErr = when {
                trimmedTitle.isEmpty() -> R.string.error_empty_title
                trimmedTitle.length > MAX_TITLE_LENGTH -> R.string.error_title_too_long
                else -> null
            }
            val descErr = if (current.description.length > MAX_DESCRIPTION_LENGTH) {
                R.string.error_description_too_long
            } else {
                null
            }

            if (titleErr != null || descErr != null) {
                current.copy(
                    titleErrorResId = titleErr,
                    descriptionErrorResId = descErr
                )
            } else {
                canStartSave = true
                snapshot = current
                current.copy(
                    isSaving = true,
                    titleErrorResId = null,
                    descriptionErrorResId = null,
                    formErrorResId = null
                )
            }
        }

        if (!canStartSave) return

        viewModelScope.launch {
            val editingId = snapshot.editingTaskId
            val saveResult = runCatching {
                if (editingId == null) {
                    val rowId = repository.insertTask(
                        title = trimmedTitle,
                        description = trimmedDescription,
                        dueDate = snapshot.dueDate,
                        priority = snapshot.priority
                    )
                    if (rowId <= 0L) error("Insert returned invalid rowId: $rowId")
                    R.string.msg_task_added
                } else {
                    val updatedRows = repository.updateTaskContent(
                        id = editingId,
                        title = trimmedTitle,
                        description = trimmedDescription,
                        dueDate = snapshot.dueDate,
                        priority = snapshot.priority
                    )
                    if (updatedRows <= 0) {
                        throw TaskMissingException()
                    }
                    R.string.msg_task_updated
                }
            }

            saveResult.onSuccess { messageRes ->
                _formState.update { it.copy(isSaving = false) }
                _uiEvents.trySend(TaskUiEvent.ShowSnackbar(messageRes))
                onSavedSuccess()
            }.onFailure { throwable ->
                if (throwable is TaskMissingException) {
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            taskNotFound = true
                        )
                    }
                } else {
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            formErrorResId = R.string.error_save_failed
                        )
                    }
                    _uiEvents.trySend(
                        TaskUiEvent.ShowSnackbar(
                            messageResId = R.string.error_save_failed,
                            isError = true
                        )
                    )
                }
            }
        }
    }

    private class TaskMissingException : IllegalStateException()

    companion object {
        fun calculateStats(tasks: List<TaskEntity>): TaskStats {
            val total = tasks.size
            val completed = tasks.count { it.isCompleted }
            val pending = total - completed
            val progress = if (total == 0) 0f else completed.toFloat() / total.toFloat()
            val percentage = if (total == 0) 0 else (progress * 100f).roundToInt()
            return TaskStats(
                totalTasks = total,
                completedTasks = completed,
                pendingTasks = pending,
                completionPercentage = percentage,
                progress = progress
            )
        }

        fun provideFactory(repository: TaskRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(TaskViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return TaskViewModel(repository) as T
                }
            }
        }
    }
}
