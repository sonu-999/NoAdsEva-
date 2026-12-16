package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.FilterSourceEntity
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.ExpressiveLoadingIndicator
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.liquidGlassBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FiltersScreen(
    sources: List<FilterSourceEntity>,
    activeRuleCount: Int,
    isSyncing: Boolean,
    onToggleSource: (id: String, enabled: Boolean) -> Unit,
    onSyncAll: () -> Unit,
    onSyncSingle: (id: String) -> Unit,
    onAddCustomSource: (name: String, url: String) -> Unit,
    onDeleteCustomSource: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("filters_screen_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Filter Lists",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Expanded AdAway & community GitHub tracker blocklists",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Summary + Sync All Banner
            item {
                LiquidGlassSurface(
                    shape = MaterialTheme.shapes.large,
                    tintColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    accentGlowColor = MaterialTheme.colorScheme.primary,
                    elevated = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Active Filter Rules",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Spacer(Modifier.height(4.dp))
                            AnimatedCounterText(
                                count = activeRuleCount.toLong(),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "${sources.count { it.isEnabled }} of ${sources.size} sources enabled",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }

                        if (isSyncing) {
                            ExpressiveLoadingIndicator(size = 46.dp)
                        } else {
                            Button(
                                onClick = onSyncAll,
                                shape = CircleShape,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("sync_all_filters_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Update All")
                            }
                        }
                    }
                }
            }

            items(sources, key = { it.id }) { source ->
                FilterSourceCard(
                    source = source,
                    isSyncing = isSyncing,
                    onToggle = { enabled -> onToggleSource(source.id, enabled) },
                    onSyncSingle = { onSyncSingle(source.id) },
                    onDelete = { onDeleteCustomSource(source.id) },
                )
            }
        }

        LiquidGlassSurface(
            shape = CircleShape,
            tintColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            accentGlowColor = MaterialTheme.colorScheme.primary,
            elevated = true,
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .height(52.dp)
                .testTag("add_filter_source_fab"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add Hosts URL", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    AnimatedVisibility(visible = showAddDialog, enter = fadeIn(), exit = fadeOut()) {
        if (showAddDialog) {
            AddFilterSourceDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, url ->
                    onAddCustomSource(name, url)
                    showAddDialog = false
                },
            )
        }
    }
}

@Composable
private fun FilterSourceCard(
    source: FilterSourceEntity,
    isSyncing: Boolean,
    onToggle: (Boolean) -> Unit,
    onSyncSingle: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (source.isEnabled) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        tonalElevation = if (source.isEnabled) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassBorder(MaterialTheme.shapes.large)
            .testTag("filter_source_card_${source.id}"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = source.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CategoryBadgePill(
                            label = source.categoryTag,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        CategoryBadgePill(
                            label = source.lastSyncStatus,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Switch(
                    checked = source.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("filter_switch_${source.id}"),
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = source.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = source.url,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val syncedText = if (source.lastSyncedAt > 0L) {
                    " • ${dateFormat.format(Date(source.lastSyncedAt))}"
                } else {
                    ""
                }
                Text(
                    text = "${String.format("%,d", source.domainCount)} domains$syncedText",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row {
                    if (!source.isBuiltIn) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove custom source",
                            )
                        }
                    }
                    IconButton(
                        onClick = onSyncSingle,
                        enabled = !isSyncing,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Sync ${source.name}",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddFilterSourceDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://raw.githubusercontent.com/") }
    val isValid = remember(url) {
        url.startsWith("https://", ignoreCase = true) && url.length > 12
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            shape = MaterialTheme.shapes.extraLarge,
            elevated = true,
            accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Add Hosts Source", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Paste a raw GitHub or hosts-format blocklist URL (supports 0.0.0.0, 127.0.0.1, and ||domain^ syntax).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("List Name") },
                    placeholder = { Text("e.g. OISD Small") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Raw Hosts URL") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(name, url) },
                        enabled = isValid,
                        shape = CircleShape,
                    ) {
                        Text("Add & Sync")
                    }
                }
            }
        }
    }
}
