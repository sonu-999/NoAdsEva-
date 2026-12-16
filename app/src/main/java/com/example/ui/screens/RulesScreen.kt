package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.UserRuleEntity
import com.example.domain.engine.FilterEngine
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.liquidGlassBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalShieldSemanticColors

private enum class RulesTabFilter(val label: String) {
    ALL("All"),
    BLOCK("Blocked"),
    ALLOW("Allowed"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
    rules: List<UserRuleEntity>,
    onAddRule: (domain: String, ruleType: String, note: String) -> Unit,
    onDeleteRule: (domain: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by rememberSaveable { mutableStateOf(RulesTabFilter.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    val semantic = LocalShieldSemanticColors.current

    val filteredRules = remember(rules, selectedFilter, searchQuery) {
        rules.filter { rule ->
            val matchesTab = when (selectedFilter) {
                RulesTabFilter.ALL -> true
                RulesTabFilter.BLOCK -> rule.ruleType == "BLOCK"
                RulesTabFilter.ALLOW -> rule.ruleType == "ALLOW"
            }
            val matchesQuery = searchQuery.isBlank() ||
                rule.domain.contains(searchQuery.trim(), ignoreCase = true) ||
                rule.note.contains(searchQuery.trim(), ignoreCase = true)
            matchesTab && matchesQuery
        }
    }

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Custom Rules",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Override AdAway lists with personal allowlist and blocklist domains",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    RulesTabFilter.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = selectedFilter == tab,
                            onClick = { selectedFilter = tab },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = RulesTabFilter.entries.size,
                            ),
                        ) {
                            Text(tab.label)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search custom domains...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (filteredRules.isEmpty()) {
                item {
                    LiquidGlassSurface(
                        shape = MaterialTheme.shapes.large,
                        elevated = true,
                        accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Rule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No custom rules yet",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Add a domain to always block or always allow regardless of active AdAway lists.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(filteredRules, key = { it.domain }) { rule ->
                    val isBlock = rule.ruleType == "BLOCK"
                    val accent = if (isBlock) semantic.blockedAccent else semantic.protectedAccent
                    val badgeBg = if (isBlock) semantic.blockedContainer else semantic.protectedContainer

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassBorder(MaterialTheme.shapes.medium),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isBlock) Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.domain,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (rule.note.isNotBlank()) {
                                    Text(
                                        text = rule.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            CategoryBadgePill(
                                label = if (isBlock) "Block" else "Allow",
                                containerColor = badgeBg,
                                contentColor = accent,
                            )
                            IconButton(
                                onClick = { onDeleteRule(rule.domain) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete rule",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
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
                .testTag("add_custom_rule_fab"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add Rule", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    AnimatedVisibility(visible = showAddDialog, enter = fadeIn(), exit = fadeOut()) {
        if (showAddDialog) {
            AddRuleDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { domain, type, note ->
                    onAddRule(domain, type, note)
                    showAddDialog = false
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRuleDialog(
    onDismiss: () -> Unit,
    onConfirm: (domain: String, ruleType: String, note: String) -> Unit,
) {
    var domain by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var ruleType by remember { mutableStateOf("BLOCK") }
    val isValidDomain = remember(domain) { FilterEngine.normalizeDomain(domain) != null }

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
                Text("Add Domain Rule", style = MaterialTheme.typography.headlineSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("BLOCK" to "Block", "ALLOW" to "Allow").forEachIndexed { idx, (type, label) ->
                        SegmentedButton(
                            selected = ruleType == type,
                            onClick = { ruleType = type },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                        ) {
                            Text(label)
                        }
                    }
                }

                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("Domain") },
                    placeholder = { Text("tracker.example.com") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rule_domain_input"),
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("App telemetry or exception") },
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
                        onClick = { onConfirm(domain, ruleType, note) },
                        enabled = isValidDomain,
                        shape = CircleShape,
                        modifier = Modifier.testTag("save_rule_button"),
                    ) {
                        Text("Save Rule")
                    }
                }
            }
        }
    }
}
