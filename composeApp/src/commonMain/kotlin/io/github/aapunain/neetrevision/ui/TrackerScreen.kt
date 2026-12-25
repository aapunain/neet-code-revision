package io.github.aapunain.neetrevision.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aapunain.neetrevision.domain.FilteredTopicSection
import io.github.aapunain.neetrevision.domain.RevisionFilter
import io.github.aapunain.neetrevision.model.Topic
import io.github.aapunain.neetrevision.presentation.ConnectState
import io.github.aapunain.neetrevision.presentation.RevisionSummary
import io.github.aapunain.neetrevision.presentation.SaveStatus
import io.github.aapunain.neetrevision.presentation.TrackerUiState
import io.github.aapunain.neetrevision.presentation.TrackerViewModel
import io.github.aapunain.neetrevision.ui.components.ConfirmNewRevisionDialog
import io.github.aapunain.neetrevision.ui.components.ConnectDialog
import io.github.aapunain.neetrevision.ui.components.QuestionRow
import io.github.aapunain.neetrevision.ui.theme.NeetCodeColors

@Composable
fun TrackerScreen(viewModel: TrackerViewModel) {
    val state by viewModel.state.collectAsState()
    var confirmNewRevision by remember { mutableStateOf(false) }

    // Surface provides the default content (text) color for everything below.
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 960.dp)
                .padding(horizontal = 16.dp),
        ) {
            Header(
                state = state,
                onNewRevision = { if (state.isConnected) confirmNewRevision = true else viewModel.openConnect() },
                onConnect = viewModel::openConnect,
                onDisconnect = viewModel::disconnect,
                onRetrySave = viewModel::retrySave,
            )
            RevisionTabs(state.revisions, state.selectedRevision, state.currentRevision, viewModel::selectRevision)
            state.notice?.let { Notice(it, onDismiss = viewModel::dismissNotice) }
            if (!state.isLoading && state.loadError == null) {
                FilterBar(
                    state = state,
                    onSelectFilter = viewModel::setFilter,
                    onToggleAll = viewModel::toggleAllTopics,
                )
            }
            Body(
                state = state,
                onRetry = viewModel::load,
                onToggleCollapse = viewModel::toggleTopicCollapsed,
                onSetDone = viewModel::setDone,
            )
        }
    }

    if (confirmNewRevision) {
        ConfirmNewRevisionDialog(
            nextNumber = (state.currentRevision ?: 0) + 1,
            onConfirm = {
                confirmNewRevision = false
                viewModel.startNewRevision()
            },
            onDismiss = { confirmNewRevision = false },
        )
    }
    (state.connect as? ConnectState.Open)?.let { connect ->
        ConnectDialog(state = connect, onConnect = viewModel::connect, onDismiss = viewModel::closeConnect)
    }
}

@Composable
private fun Header(
    state: TrackerUiState,
    onNewRevision: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onRetrySave: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text("NeetCode Revision", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            if (!state.isLoading && state.loadError == null) {
                Text(
                    "${state.doneCount} / ${state.totalCount} revised in Revision ${state.selectedRevision}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                )
            }
        }
        SaveStatusLabel(state.saveStatus, onRetrySave)
        if (state.isConnected) {
            TextButton(onClick = onDisconnect) { Text("Disconnect", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            OutlinedButton(onClick = onConnect) { Text("Connect GitHub") }
        }
        Button(onClick = onNewRevision, enabled = !state.isLoading && state.loadError == null) { Text("New revision") }
    }
}

@Composable
private fun SaveStatusLabel(
    status: SaveStatus,
    onRetry: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    when (status) {
        SaveStatus.Synced -> {
            return
        }

        SaveStatus.Pending -> {
            Text("Unsaved changes…", color = muted, fontSize = 13.sp)
        }

        SaveStatus.Saving -> {
            Text("Saving…", color = muted, fontSize = 13.sp)
        }

        is SaveStatus.Failed -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Save failed: ${status.message}", color = NeetCodeColors.Error, fontSize = 13.sp)
                TextButton(onClick = onRetry) { Text("Retry") }
            }
        }
    }
}

@Composable
private fun RevisionTabs(
    revisions: List<RevisionSummary>,
    selected: Int?,
    current: Int?,
    onSelect: (Int) -> Unit,
) {
    if (revisions.size < 2) return
    LazyRow(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(revisions.reversed(), key = { it.number }) { revision ->
            val isSelected = revision.number == selected
            val label = if (revision.number == current) "Revision ${revision.number} (current)" else "Revision ${revision.number}"
            Text(
                text = "$label · ${revision.doneCount} done",
                fontSize = 13.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .clickable { onSelect(revision.number) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun FilterBar(
    state: TrackerUiState,
    onSelectFilter: (RevisionFilter) -> Unit,
    onToggleAll: () -> Unit,
) {
    val pillShape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RevisionFilter.entries.forEach { option ->
            val isSelected = option == state.filter
            val count =
                when (option) {
                    RevisionFilter.ALL -> state.totalCount
                    RevisionFilter.NOT_REVISED -> state.notRevisedCount
                    RevisionFilter.REVISED -> state.doneCount
                }
            Text(
                text = "${option.label} ($count)",
                fontSize = 13.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .clip(pillShape)
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, pillShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(role = Role.RadioButton) { onSelectFilter(option) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        if (state.visibleSections.isNotEmpty()) {
            TextButton(onClick = onToggleAll) {
                Text(
                    if (state.allVisibleCollapsed) "Expand all" else "Collapse all",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Notice(
    text: String,
    onDismiss: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    ) {
        Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f), fontSize = 14.sp)
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    }
}

@Composable
private fun Body(
    state: TrackerUiState,
    onRetry: () -> Unit,
    onToggleCollapse: (Topic) -> Unit,
    onSetDone: (String, Boolean) -> Unit,
) {
    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }

        state.loadError != null -> {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Could not load progress: ${state.loadError}", color = NeetCodeColors.Error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRetry) { Text("Retry") }
            }
        }

        else -> {
            val uriHandler = LocalUriHandler.current
            val visibleSections = state.visibleSections
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!state.isViewingCurrent) {
                    item { ReadOnlyBanner("Viewing a past revision (read-only).") }
                }
                if (visibleSections.isEmpty()) {
                    item {
                        val message =
                            when (state.filter) {
                                RevisionFilter.NOT_REVISED -> "All questions are revised in Revision ${state.selectedRevision}."
                                RevisionFilter.REVISED -> "No revised questions in Revision ${state.selectedRevision}."
                                RevisionFilter.ALL -> "No questions to display."
                            }
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
                        }
                    }
                } else {
                    items(visibleSections, key = { it.topic.name }) { section ->
                        TopicCard(
                            section = section,
                            isCollapsed = section.topic in state.collapsedTopics,
                            showActions = state.isViewingCurrent,
                            onToggleCollapse = { onToggleCollapse(section.topic) },
                            onOpen = { uriHandler.openUri(it) },
                            onSetDone = onSetDone,
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun ReadOnlyBanner(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
}

@Composable
private fun TopicCard(
    section: FilteredTopicSection,
    isCollapsed: Boolean,
    showActions: Boolean,
    onToggleCollapse: () -> Unit,
    onOpen: (String) -> Unit,
    onSetDone: (String, Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(onClick = onToggleCollapse)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Chevron(isExpanded = !isCollapsed)
                Spacer(Modifier.width(10.dp))
                Text(section.topic.title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Text("${section.doneCount} / ${section.total}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (section.total == 0) 0f else section.doneCount.toFloat() / section.total },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = NeetCodeColors.Solved,
                trackColor = MaterialTheme.colorScheme.outline,
                drawStopIndicator = {},
            )
        }
        AnimatedVisibility(visible = !isCollapsed) {
            Column {
                section.items.forEach { item ->
                    QuestionRow(
                        item = item,
                        showAction = showActions,
                        onOpen = { onOpen(item.question.neetCodeUrl) },
                        onToggle = { onSetDone(item.question.slug, !item.isDone) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Chevron(isExpanded: Boolean) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val rotation by animateFloatAsState(if (isExpanded) 0f else -90f)
    Canvas(Modifier.size(16.dp).graphicsLayer { rotationZ = rotation }) {
        val path =
            Path().apply {
                moveTo(size.width * 0.22f, size.height * 0.36f)
                lineTo(size.width * 0.50f, size.height * 0.66f)
                lineTo(size.width * 0.78f, size.height * 0.36f)
            }
        drawPath(path, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
