package io.github.aapunain.neetrevision.presentation

import io.github.aapunain.neetrevision.catalog.QuestionCatalog
import io.github.aapunain.neetrevision.data.ProgressException
import io.github.aapunain.neetrevision.data.ProgressRepository
import io.github.aapunain.neetrevision.data.TokenStore
import io.github.aapunain.neetrevision.domain.RevisionFilter
import io.github.aapunain.neetrevision.domain.RevisionRules
import io.github.aapunain.neetrevision.model.ProgressData
import io.github.aapunain.neetrevision.model.Question
import io.github.aapunain.neetrevision.model.Topic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * State holder for the revision tracker screen. Platform-independent; UI layers only render
 * [state] and call the public functions.
 *
 * Saving: edits update the UI immediately and are committed after [saveDelay] of inactivity, so
 * rapid clicks produce one commit. Starting a revision saves immediately.
 *
 * @param scope must be single-threaded (UI scope); state is not guarded for parallel access.
 * @param nowIso returns the current UTC instant as ISO-8601.
 */
class TrackerViewModel(
    private val repository: ProgressRepository,
    private val tokenStore: TokenStore,
    private val scope: CoroutineScope,
    private val nowIso: () -> String,
    private val catalog: List<Question> = QuestionCatalog.questions,
    private val saveDelay: Duration = 1.5.seconds,
) {
    private val catalogSlugs = catalog.map { it.slug }.toSet()
    private val _state = MutableStateFlow(TrackerUiState(isConnected = tokenStore.read() != null))
    val state: StateFlow<TrackerUiState> = _state.asStateFlow()

    private var data = ProgressData()
    private var version: String? = null
    private var dirty = false
    private var pendingSave: Job? = null
    private val saveMutex = Mutex()

    /** True while there are edits not yet stored; the web app warns before closing the tab. */
    val hasUnsavedChanges: Boolean get() = dirty

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(isLoading = true, loadError = null) }
        scope.launch {
            try {
                val snapshot = repository.load(tokenStore.read())
                data = RevisionRules.ensureStarted(snapshot.data, nowIso())
                version = snapshot.version
                dirty = false
                publish(selected = RevisionRules.currentRevision(data)?.number)
                _state.update { it.copy(isLoading = false, saveStatus = SaveStatus.Synced) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProgressException) {
                _state.update { it.copy(isLoading = false, loadError = e.userMessage()) }
            }
        }
    }

    fun selectRevision(number: Int) {
        if (data.revisions.any { it.number == number }) publish(selected = number)
    }

    fun setFilter(filter: RevisionFilter) {
        _state.update { it.copy(filter = filter) }
    }

    fun toggleTopicCollapsed(topic: Topic) {
        _state.update { state ->
            val updated = if (topic in state.collapsedTopics) state.collapsedTopics - topic else state.collapsedTopics + topic
            state.copy(collapsedTopics = updated)
        }
    }

    fun toggleAllTopics() {
        val visible =
            _state.value.visibleSections
                .map { it.topic }
                .toSet()
        if (visible.isEmpty()) return
        _state.update { state ->
            val updated = if (state.allVisibleCollapsed) state.collapsedTopics - visible else state.collapsedTopics + visible
            state.copy(collapsedTopics = updated)
        }
    }

    /** Marks a question done/not done in the current revision. Asks to connect when no token is stored. */
    fun setDone(
        slug: String,
        done: Boolean,
    ) {
        if (!_state.value.isConnected) {
            openConnect()
            return
        }
        if (!_state.value.canEdit) return
        data = RevisionRules.setDone(data, slug, done)
        dirty = true
        publish()
        _state.update { it.copy(saveStatus = SaveStatus.Pending) }
        scheduleSave()
    }

    /** Starts the next revision (all questions reset). The UI must confirm with the user first. */
    fun startNewRevision() {
        if (!_state.value.isConnected) {
            openConnect()
            return
        }
        data = RevisionRules.startNewRevision(data, nowIso())
        dirty = true
        publish(selected = RevisionRules.currentRevision(data)?.number)
        pendingSave?.cancel()
        scope.launch { flush() }
    }

    /** Retries a failed save. */
    fun retrySave() {
        pendingSave?.cancel()
        scope.launch { flush() }
    }

    fun openConnect() = _state.update { it.copy(connect = ConnectState.Open()) }

    fun closeConnect() = _state.update { it.copy(connect = ConnectState.Closed) }

    fun connect(token: String) {
        val trimmed = token.trim()
        if (trimmed.isEmpty()) {
            _state.update { it.copy(connect = ConnectState.Open(error = "Paste a token first")) }
            return
        }
        _state.update { it.copy(connect = ConnectState.Open(isVerifying = true)) }
        scope.launch {
            try {
                repository.verifyToken(trimmed)
                tokenStore.write(trimmed)
                _state.update { it.copy(isConnected = true, connect = ConnectState.Closed) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProgressException) {
                _state.update { it.copy(connect = ConnectState.Open(error = e.userMessage())) }
            }
        }
    }

    fun disconnect() {
        tokenStore.write(null)
        _state.update { it.copy(isConnected = false) }
    }

    fun dismissNotice() = _state.update { it.copy(notice = null) }

    private fun scheduleSave() {
        pendingSave?.cancel()
        pendingSave =
            scope.launch {
                delay(saveDelay)
                flush()
            }
    }

    private suspend fun flush() {
        saveMutex.withLock {
            if (!dirty) return
            val token = tokenStore.read() ?: return
            val snapshot = data
            _state.update { it.copy(saveStatus = SaveStatus.Saving) }
            try {
                version = repository.save(snapshot, version, token, commitMessage(snapshot))
                // Edits made while the request was in flight stay dirty and get their own save.
                dirty = data != snapshot
                _state.update { it.copy(saveStatus = if (dirty) SaveStatus.Pending else SaveStatus.Synced) }
                if (dirty) scheduleSave()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProgressException.Conflict) {
                reloadAfterConflict()
            } catch (e: ProgressException) {
                _state.update { it.copy(saveStatus = SaveStatus.Failed(e.userMessage())) }
            }
        }
    }

    private suspend fun reloadAfterConflict() {
        try {
            val snapshot = repository.load(tokenStore.read())
            data = RevisionRules.ensureStarted(snapshot.data, nowIso())
            version = snapshot.version
            dirty = false
            publish(selected = RevisionRules.currentRevision(data)?.number)
            _state.update {
                it.copy(
                    saveStatus = SaveStatus.Synced,
                    notice = "Progress was changed elsewhere. Loaded the latest version; please redo your last change.",
                )
            }
        } catch (e: ProgressException) {
            _state.update { it.copy(saveStatus = SaveStatus.Failed(e.userMessage())) }
        }
    }

    private fun publish(selected: Int? = _state.value.selectedRevision) {
        val current = RevisionRules.currentRevision(data)
        val shown = data.revisions.firstOrNull { it.number == selected } ?: current
        _state.update {
            it.copy(
                revisions =
                    data.revisions.sortedBy { r -> r.number }.map { r ->
                        RevisionSummary(r.number, r.startedAt.take(10), r.completed.count { s -> s in catalogSlugs })
                    },
                selectedRevision = shown?.number,
                currentRevision = current?.number,
                sections = RevisionRules.sections(catalog, shown),
            )
        }
    }

    private fun commitMessage(snapshot: ProgressData): String {
        val current = RevisionRules.currentRevision(snapshot) ?: return "progress: update"
        val done = current.completed.count { it in catalogSlugs }
        return "progress: revision ${current.number} - $done/${catalog.size} done"
    }
}

private fun ProgressException.userMessage(): String =
    when (this) {
        is ProgressException.Unauthorized -> message ?: "GitHub token rejected"
        is ProgressException.Conflict -> "Progress was changed elsewhere"
        is ProgressException.RateLimited -> "GitHub rate limit reached. Connect a token or try again later."
        is ProgressException.Network -> "Network error. Check your connection and retry."
        is ProgressException.Unexpected -> message ?: "Unexpected error"
    }
