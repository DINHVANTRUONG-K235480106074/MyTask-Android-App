package com.example.mytask.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.mytask.data.local.TaskEntity
import com.example.mytask.data.local.TaskPriority
import com.example.mytask.ui.theme.BorderLight
import com.example.mytask.ui.theme.BorderStrong
import com.example.mytask.ui.theme.ErrorContainer
import com.example.mytask.ui.theme.ErrorRed
import com.example.mytask.ui.theme.ErrorText
import com.example.mytask.ui.theme.PrimaryBlue
import com.example.mytask.ui.theme.SuccessContainer
import com.example.mytask.ui.theme.SuccessGreen
import com.example.mytask.ui.theme.SuccessText
import com.example.mytask.ui.theme.SurfaceSubtle
import com.example.mytask.ui.theme.SurfaceWhite
import com.example.mytask.ui.theme.TextSecondary
import com.example.mytask.ui.theme.TextTertiary
import com.example.mytask.ui.theme.WarningAmber
import com.example.mytask.ui.theme.WarningContainer
import com.example.mytask.ui.theme.WarningText
import com.example.mytask.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
    task: TaskEntity,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val priority = remember(task.priority) { TaskPriority.fromCode(task.priority) }
    val isOverdue = remember(task.dueDate, task.isCompleted) {
        task.dueDate?.let { DateUtils.isOverdue(it, task.isCompleted) } ?: false
    }

    val checkboxDesc = stringResource(R.string.cd_task_checkbox)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left: Circular checkbox with full 48.dp touch target
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Checkbox,
                        onClick = onToggleCompleted
                    )
                    .semantics { contentDescription = checkboxDesc }
                    .testTag("task_checkbox_${task.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (task.isCompleted) PrimaryBlue else Color.Transparent
                        )
                        .border(
                            width = 2.dp,
                            color = if (task.isCompleted) PrimaryBlue else BorderStrong,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Middle: Title, optional description, due date & priority chips
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp, end = 4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (task.isCompleted) {
                            TextTertiary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (task.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("task_title_${task.id}")
                )

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (task.isCompleted) TextTertiary else TextSecondary
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    task.dueDate?.let { dueMillis ->
                        DueDateChip(
                            dueDateMillis = dueMillis,
                            isOverdue = isOverdue,
                            isCompleted = task.isCompleted
                        )
                    }
                    PriorityChip(
                        priority = priority,
                        isCompleted = task.isCompleted
                    )
                }
            }

            // Right: Overflow menu button with 48.dp touch target
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("task_menu_button_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_task_menu),
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = SurfaceWhite
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.menu_edit),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                        modifier = Modifier.testTag("task_menu_edit_${task.id}")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.menu_delete),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ErrorRed
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                        modifier = Modifier.testTag("task_menu_delete_${task.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun DueDateChip(
    dueDateMillis: Long,
    isOverdue: Boolean,
    isCompleted: Boolean
) {
    val bgColor = when {
        isCompleted -> SurfaceSubtle
        isOverdue -> ErrorContainer
        else -> SurfaceSubtle
    }
    val fgColor = when {
        isCompleted -> TextTertiary
        isOverdue -> ErrorText
        else -> TextSecondary
    }
    val formattedDate = remember(dueDateMillis) { DateUtils.formatDueDate(dueDateMillis) }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stringResource(R.string.due_date_prefix, formattedDate),
                style = MaterialTheme.typography.labelMedium.copy(color = fgColor)
            )
        }
    }
}

@Composable
private fun PriorityChip(
    priority: TaskPriority,
    isCompleted: Boolean
) {
    val (bgColor, dotColor, textColor, labelRes) = when (priority) {
        TaskPriority.HIGH -> PriorityVisuals(
            bgColor = if (isCompleted) SurfaceSubtle else ErrorContainer,
            dotColor = if (isCompleted) TextTertiary else ErrorRed,
            textColor = if (isCompleted) TextTertiary else ErrorText,
            labelRes = R.string.priority_high
        )
        TaskPriority.MEDIUM -> PriorityVisuals(
            bgColor = if (isCompleted) SurfaceSubtle else WarningContainer,
            dotColor = if (isCompleted) TextTertiary else WarningAmber,
            textColor = if (isCompleted) TextTertiary else WarningText,
            labelRes = R.string.priority_medium
        )
        TaskPriority.LOW -> PriorityVisuals(
            bgColor = if (isCompleted) SurfaceSubtle else SuccessContainer,
            dotColor = if (isCompleted) TextTertiary else SuccessGreen,
            textColor = if (isCompleted) TextTertiary else SuccessText,
            labelRes = R.string.priority_low
        )
    }

    val priorityLabel = stringResource(labelRes)

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = stringResource(R.string.priority_prefix, priorityLabel),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = textColor,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

private data class PriorityVisuals(
    val bgColor: Color,
    val dotColor: Color,
    val textColor: Color,
    val labelRes: Int
)
