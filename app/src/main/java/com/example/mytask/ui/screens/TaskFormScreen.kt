package com.example.mytask.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.mytask.data.local.TaskPriority
import com.example.mytask.ui.theme.BackgroundLight
import com.example.mytask.ui.theme.BorderLight
import com.example.mytask.ui.theme.BorderStrong
import com.example.mytask.ui.theme.ErrorContainer
import com.example.mytask.ui.theme.ErrorRed
import com.example.mytask.ui.theme.ErrorText
import com.example.mytask.ui.theme.PrimaryBlue
import com.example.mytask.ui.theme.SuccessContainer
import com.example.mytask.ui.theme.SuccessGreen
import com.example.mytask.ui.theme.SuccessText
import com.example.mytask.ui.theme.SurfaceWhite
import com.example.mytask.ui.theme.TextSecondary
import com.example.mytask.ui.theme.TextTertiary
import com.example.mytask.ui.theme.WarningAmber
import com.example.mytask.ui.theme.WarningContainer
import com.example.mytask.ui.theme.WarningText
import com.example.mytask.util.DateUtils
import com.example.mytask.viewmodel.MAX_DESCRIPTION_LENGTH
import com.example.mytask.viewmodel.MAX_TITLE_LENGTH
import com.example.mytask.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    taskId: Long?,
    viewModel: TaskViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        if (taskId != null) {
            viewModel.loadTaskForEdit(taskId)
        }
    }

    BackHandler(enabled = !formState.isSaving) {
        onNavigateBack()
    }

    val isEditMode = taskId != null
    val topBarTitle = stringResource(
        if (isEditMode) R.string.screen_edit_task else R.string.screen_add_task
    )
    val saveButtonLabel = stringResource(
        if (isEditMode) R.string.action_save_changes else R.string.action_save_task
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { if (!formState.isSaving) onNavigateBack() },
                        modifier = Modifier.testTag("form_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundLight,
                    scrolledContainerColor = SurfaceWhite
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            when {
                formState.isLoadingTask -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.loading_task),
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }

                formState.taskNotFound -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .padding(24.dp)
                            .testTag("task_not_found_state"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ErrorContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.error_task_not_found),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onNavigateBack,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_go_back),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Error banner if DB save failed
                        formState.formErrorResId?.let { errorRes ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = ErrorContainer,
                                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(errorRes),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = ErrorText
                                        )
                                    )
                                }
                            }
                        }

                        // 1. Title Field
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = formState.title,
                                onValueChange = viewModel::onFormTitleChange,
                                label = { Text(stringResource(R.string.field_title_label)) },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.field_title_placeholder),
                                        color = TextTertiary
                                    )
                                },
                                isError = formState.titleErrorResId != null,
                                supportingText = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formState.titleErrorResId?.let { res ->
                                                if (res == R.string.error_title_too_long) {
                                                    stringResource(res, MAX_TITLE_LENGTH)
                                                } else {
                                                    stringResource(res)
                                                }
                                            } ?: "",
                                            color = if (formState.titleErrorResId != null) {
                                                ErrorRed
                                            } else {
                                                Color.Transparent
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("form_title_error")
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.char_counter_format,
                                                formState.title.length,
                                                MAX_TITLE_LENGTH
                                            ),
                                            color = if (formState.title.length > MAX_TITLE_LENGTH) {
                                                ErrorRed
                                            } else {
                                                TextTertiary
                                            }
                                        )
                                    }
                                },
                                singleLine = true,
                                enabled = !formState.isSaving,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceWhite,
                                    unfocusedContainerColor = SurfaceWhite,
                                    errorContainerColor = SurfaceWhite,
                                    focusedBorderColor = PrimaryBlue,
                                    unfocusedBorderColor = BorderLight,
                                    errorBorderColor = ErrorRed,
                                    cursorColor = PrimaryBlue
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_title_input")
                            )
                        }

                        // 2. Description Field
                        OutlinedTextField(
                            value = formState.description,
                            onValueChange = viewModel::onFormDescriptionChange,
                            label = { Text(stringResource(R.string.field_description_label)) },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.field_description_placeholder),
                                    color = TextTertiary
                                )
                            },
                            isError = formState.descriptionErrorResId != null,
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = formState.descriptionErrorResId?.let { res ->
                                            stringResource(res, MAX_DESCRIPTION_LENGTH)
                                        } ?: "",
                                        color = if (formState.descriptionErrorResId != null) {
                                            ErrorRed
                                        } else {
                                            Color.Transparent
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.char_counter_format,
                                            formState.description.length,
                                            MAX_DESCRIPTION_LENGTH
                                        ),
                                        color = if (formState.description.length > MAX_DESCRIPTION_LENGTH) {
                                            ErrorRed
                                        } else {
                                            TextTertiary
                                        }
                                    )
                                }
                            },
                            minLines = 3,
                            maxLines = 5,
                            enabled = !formState.isSaving,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceWhite,
                                unfocusedContainerColor = SurfaceWhite,
                                errorContainerColor = SurfaceWhite,
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = BorderLight,
                                errorBorderColor = ErrorRed,
                                cursorColor = PrimaryBlue
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_description_input")
                        )

                        // 3. Due Date Field
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.field_due_date_label),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !formState.isSaving) {
                                        focusManager.clearFocus()
                                        showDatePicker = true
                                    }
                                    .testTag("form_due_date_field"),
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(
                                    1.dp,
                                    if (formState.dueDate != null) PrimaryBlue.copy(alpha = 0.6f)
                                    else BorderLight
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 14.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = stringResource(R.string.cd_pick_date),
                                        tint = if (formState.dueDate != null) PrimaryBlue else TextSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = formState.dueDate?.let {
                                            DateUtils.formatDueDate(it)
                                        } ?: stringResource(R.string.field_due_date_placeholder),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (formState.dueDate != null) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                TextTertiary
                                            },
                                            fontWeight = if (formState.dueDate != null) {
                                                FontWeight.Medium
                                            } else {
                                                FontWeight.Normal
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("form_due_date_value")
                                    )
                                    if (formState.dueDate != null) {
                                        IconButton(
                                            onClick = { viewModel.onFormDueDateChange(null) },
                                            enabled = !formState.isSaving,
                                            modifier = Modifier.testTag("form_clear_date_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_clear_date),
                                                tint = TextSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Priority Selector
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.field_priority_label),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            PrioritySelector(
                                selectedPriority = formState.priority,
                                enabled = !formState.isSaving,
                                onPrioritySelected = viewModel::onFormPriorityChange
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 5. Save Button
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.onSaveTask(onSavedSuccess = onNavigateBack)
                            },
                            enabled = !formState.isSaving,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryBlue,
                                contentColor = Color.White,
                                disabledContainerColor = PrimaryBlue.copy(alpha = 0.6f),
                                disabledContentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("form_save_button")
                        ) {
                            if (formState.isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Text(
                                text = saveButtonLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = remember { DateUtils.todayStartOfDayUtcMillis() }
        val initialUtcMillis = remember(formState.dueDate) {
            formState.dueDate?.let { DateUtils.localEpochMillisToUtcDatePickerMillis(it) }
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year >= java.time.LocalDate.now().year
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = SurfaceWhite),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtc ->
                            val localMillis = DateUtils.utcDatePickerMillisToLocalEpochMillis(selectedUtc)
                            viewModel.onFormDueDateChange(localMillis)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm),
                        color = PrimaryBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.testTag("date_picker_cancel_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = TextSecondary
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = stringResource(R.string.date_picker_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                    )
                },
                colors = DatePickerDefaults.colors(
                    containerColor = SurfaceWhite,
                    selectedDayContainerColor = PrimaryBlue,
                    selectedDayContentColor = Color.White,
                    todayDateBorderColor = PrimaryBlue,
                    todayContentColor = PrimaryBlue
                )
            )
        }
    }
}

@Composable
private fun PrioritySelector(
    selectedPriority: TaskPriority,
    enabled: Boolean,
    onPrioritySelected: (TaskPriority) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        PriorityOption(
            priority = TaskPriority.LOW,
            labelRes = R.string.priority_low,
            dotColor = SuccessGreen,
            selectedBg = SuccessContainer,
            selectedBorder = SuccessGreen,
            selectedText = SuccessText
        ),
        PriorityOption(
            priority = TaskPriority.MEDIUM,
            labelRes = R.string.priority_medium,
            dotColor = WarningAmber,
            selectedBg = WarningContainer,
            selectedBorder = WarningAmber,
            selectedText = WarningText
        ),
        PriorityOption(
            priority = TaskPriority.HIGH,
            labelRes = R.string.priority_high,
            dotColor = ErrorRed,
            selectedBg = ErrorContainer,
            selectedBorder = ErrorRed,
            selectedText = ErrorText
        )
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedPriority == option.priority
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled) {
                        onPrioritySelected(option.priority)
                    }
                    .testTag("priority_option_${option.priority.code.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) option.selectedBg else SurfaceWhite,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) option.selectedBorder else BorderLight
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) option.dotColor else BorderStrong)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(option.labelRes),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) option.selectedText else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private data class PriorityOption(
    val priority: TaskPriority,
    val labelRes: Int,
    val dotColor: Color,
    val selectedBg: Color,
    val selectedBorder: Color,
    val selectedText: Color
)
