package com.lastwave.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lastwave.app.data.admin.AdminDayViews
import com.lastwave.app.data.admin.AdminNotice
import com.lastwave.app.data.admin.AdminStats
import com.lastwave.app.ui.common.ExpressiveHeader
import com.lastwave.app.ui.common.GlassHeaderLayout
import com.lastwave.app.ui.common.LiquidGlassCard
import com.lastwave.app.ui.common.adaptiveContentWidth
import com.lastwave.app.ui.common.safeDrawingBottomPadding
import com.lastwave.app.ui.player.LocalMiniPlayerScrollClearance
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Native mirror of the site's /admin dashboard: the same name gate, visitor
 * numbers and notice composer, against the same abhinavzmp.bond backend.
 */
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        GlassHeaderLayout(
            modifier = Modifier
                .fillMaxSize()
                .adaptiveContentWidth(maxWidth = 860.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            header = { headerModifier, headerBackdrop ->
                ExpressiveHeader(
                    modifier = headerModifier,
                    backdrop = headerBackdrop,
                    title = "Admin",
                    subtitle = if (state.locked) "Name required" else "Site dashboard",
                    onBack = onBack,
                )
            },
        ) { headerInset ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp + headerInset,
                    bottom = 28.dp + LocalMiniPlayerScrollClearance.current + safeDrawingBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.locked) {
                    item {
                        GateCard(
                            loading = state.loading,
                            error = state.error,
                            onUnlock = viewModel::unlock,
                        )
                    }
                } else {
                    item { StatsGrid(state.stats) }
                    item { WeekChart(state.stats?.last7.orEmpty()) }
                    item { TopPages(state.stats) }
                    item {
                        NoticeComposer(
                            sending = state.sending,
                            sent = state.sent,
                            onSend = viewModel::send,
                        )
                    }
                    state.stats?.notice?.let { notice ->
                        item { ActiveNotice(notice, onClear = viewModel::clearNotice) }
                    }
                    item { History(state.stats?.history.orEmpty()) }
                    item {
                        OutlinedButton(
                            onClick = viewModel::lock,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Lock admin")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GateCard(
    loading: Boolean,
    error: String?,
    onUnlock: (String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Key,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Unlock admin",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Enter the admin name. It is checked by the server and never saved on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Admin name") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onUnlock(name) }),
        )
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { onUnlock(name) },
            enabled = !loading && name.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (loading) "Checking…" else "Unlock")
        }
    }
}

@Composable
private fun StatsGrid(stats: AdminStats?) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Total views", stats?.totalViews?.toString() ?: "–", Modifier.weight(1f))
            StatCard("Today", stats?.todayViews?.toString() ?: "–", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Visitors today", stats?.todayVisitors?.toString() ?: "–", Modifier.weight(1f))
            StatCard("Last visit", formatTime(stats?.lastSeen) ?: "–", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    LiquidGlassCard(modifier = modifier) {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WeekChart(days: List<AdminDayViews>) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Last 7 days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        val max = (days.maxOfOrNull { it.views } ?: 0).coerceAtLeast(1)
        Row(
            modifier = Modifier.fillMaxWidth().height(140.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            for (day in days) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        day.views.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((16 + 84 * day.views / max).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        day.day.takeLast(5),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopPages(stats: AdminStats?) {
    val pages = stats?.topPages.orEmpty()
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Top pages", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (pages.isEmpty()) {
            Text(
                "No page views yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        for (page in pages) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    page.path,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    page.views.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun NoticeComposer(
    sending: Boolean,
    sent: Boolean,
    onSend: (String, String) -> Unit,
) {
    var message by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf("info") }
    LaunchedEffect(sent) {
        if (sent) message = ""
    }
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Send notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Shows a banner on the site for every visitor until cleared.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { if (it.length <= 280) message = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Message") },
            minLines = 2,
            supportingText = { Text("${message.length}/280") },
        )
        Spacer(Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (option in listOf("info", "success", "warning")) {
                FilterChip(
                    selected = level == option,
                    onClick = { level = option },
                    label = { Text(option.replaceFirstChar { it.uppercase() }) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onSend(message, level) },
            enabled = !sending && message.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (sending) "Sending…" else "Send")
        }
    }
}

@Composable
private fun ActiveNotice(notice: AdminNotice, onClear: () -> Unit) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            "LIVE NOTICE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(6.dp))
        Text(notice.message, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "${notice.level} · ${formatTime(notice.createdAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
            Text("Clear notice")
        }
    }
}

@Composable
private fun History(history: List<AdminNotice>) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            Text(
                "Nothing sent yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        for (entry in history) {
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Text(entry.message, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${entry.level} · ${formatTime(entry.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatTime(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    return runCatching {
        val parsed = java.time.Instant.parse(iso)
        SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date.from(parsed))
    }.getOrNull() ?: iso
}
