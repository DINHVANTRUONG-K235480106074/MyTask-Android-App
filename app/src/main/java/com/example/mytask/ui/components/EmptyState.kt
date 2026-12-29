package com.example.mytask.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.mytask.ui.theme.PrimaryBlue
import com.example.mytask.ui.theme.PrimaryContainerBlue
import com.example.mytask.ui.theme.SurfaceSubtle
import com.example.mytask.ui.theme.TextSecondary
import com.example.mytask.viewmodel.EmptyStateType

@Composable
fun EmptyState(
    type: EmptyStateType,
    onAddTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, titleRes, descRes, showAddButton) = when (type) {
        EmptyStateType.NO_TASKS -> EmptyStateContent(
            icon = Icons.Rounded.CheckCircleOutline,
            titleRes = R.string.empty_no_tasks_title,
            descRes = R.string.empty_no_tasks_desc,
            showAddButton = true
        )
        EmptyStateType.NO_MATCH_FILTER -> EmptyStateContent(
            icon = Icons.Rounded.FilterListOff,
            titleRes = R.string.empty_filter_title,
            descRes = R.string.empty_filter_desc,
            showAddButton = false
        )
        EmptyStateType.NO_MATCH_SEARCH -> EmptyStateContent(
            icon = Icons.Rounded.SearchOff,
            titleRes = R.string.empty_search_title,
            descRes = R.string.empty_search_desc,
            showAddButton = false
        )
        EmptyStateType.NONE -> return
    }

    val iconBg = if (type == EmptyStateType.NO_TASKS) PrimaryContainerBlue else SurfaceSubtle
    val iconTint = if (type == EmptyStateType.NO_TASKS) PrimaryBlue else TextSecondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp)
            .testTag("empty_state_${type.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onBackground
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(descRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextSecondary
            ),
            textAlign = TextAlign.Center
        )

        if (showAddButton) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onAddTaskClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_add_task_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.action_add_task),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private data class EmptyStateContent(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val titleRes: Int,
    val descRes: Int,
    val showAddButton: Boolean
)
