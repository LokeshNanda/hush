package dev.hush.launcher.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.domain.AppSearch

/**
 * Full alphabetical list with type-to-filter and toggles. Used for choosing
 * favorites and distracting apps (Settings, Onboarding). This is a picker,
 * not a launch surface — apps cannot be opened from here, so it does not
 * undermine the no-drawer rule.
 */
@Composable
fun AppPicker(
    apps: List<AppInfo>,
    selectedIds: Set<String>,
    onToggle: (AppInfo) -> Unit,
    title: String,
) {
    var filter by remember { mutableStateOf("") }
    val shown = if (filter.isBlank()) apps else AppSearch.filter(filter, apps)

    Column {
        Text(title, style = MaterialTheme.typography.titleLarge)
        TextField(
            value = filter,
            onValueChange = { filter = it },
            placeholder = { Text("filter") },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn {
            items(shown, key = { it.id }) { app ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(app) }
                        .padding(vertical = 12.dp),
                ) {
                    Text(
                        text = if (app.id in selectedIds) "● " else "○ ",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(app.label.lowercase(), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
