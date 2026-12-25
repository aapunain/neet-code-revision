package io.github.aapunain.neetrevision.presentation

import io.github.aapunain.neetrevision.domain.FilteredTopicSection
import io.github.aapunain.neetrevision.domain.RevisionFilter
import io.github.aapunain.neetrevision.domain.RevisionRules
import io.github.aapunain.neetrevision.domain.TopicSection
import io.github.aapunain.neetrevision.model.Topic

data class TrackerUiState(
    val isLoading: Boolean = true,
    /** Blocking error shown instead of the list (e.g. initial load failed). */
    val loadError: String? = null,
    val revisions: List<RevisionSummary> = emptyList(),
    val selectedRevision: Int? = null,
    val currentRevision: Int? = null,
    val sections: List<TopicSection> = emptyList(),
    val filter: RevisionFilter = RevisionFilter.ALL,
    val collapsedTopics: Set<Topic> = emptySet(),
    val isConnected: Boolean = false,
    val saveStatus: SaveStatus = SaveStatus.Synced,
    val connect: ConnectState = ConnectState.Closed,
    /** Non-blocking notice (e.g. data reloaded after a conflict). Cleared with [TrackerViewModel.dismissNotice]. */
    val notice: String? = null,
) {
    val isViewingCurrent: Boolean get() = selectedRevision != null && selectedRevision == currentRevision
    val canEdit: Boolean get() = isConnected && isViewingCurrent && !isLoading && loadError == null
    val doneCount: Int get() = sections.sumOf { it.doneCount }
    val totalCount: Int get() = sections.sumOf { it.total }
    val notRevisedCount: Int get() = totalCount - doneCount
    val visibleSections: List<FilteredTopicSection> get() = RevisionRules.filterSections(sections, filter)
    val allVisibleCollapsed: Boolean get() = visibleSections.isNotEmpty() && visibleSections.all { it.topic in collapsedTopics }
}

data class RevisionSummary(
    val number: Int,
    /** `yyyy-mm-dd`. */
    val startedOn: String,
    val doneCount: Int,
)

sealed interface SaveStatus {
    /** Everything is stored in the repository. */
    data object Synced : SaveStatus

    /** Local changes waiting for the save debounce. */
    data object Pending : SaveStatus

    data object Saving : SaveStatus

    data class Failed(
        val message: String,
    ) : SaveStatus
}

sealed interface ConnectState {
    data object Closed : ConnectState

    data class Open(
        val isVerifying: Boolean = false,
        val error: String? = null,
    ) : ConnectState
}
