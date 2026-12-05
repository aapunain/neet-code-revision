package io.github.aapunain.neetrevision.presentation

import io.github.aapunain.neetrevision.data.ProgressException
import io.github.aapunain.neetrevision.data.ProgressRepository
import io.github.aapunain.neetrevision.data.ProgressSnapshot
import io.github.aapunain.neetrevision.data.TokenStore
import io.github.aapunain.neetrevision.model.Difficulty
import io.github.aapunain.neetrevision.model.ProgressData
import io.github.aapunain.neetrevision.model.Question
import io.github.aapunain.neetrevision.model.Revision
import io.github.aapunain.neetrevision.model.Topic
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class TrackerViewModelTest {
    private val catalog =
        listOf(
            Question("a", "A", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
            Question("b", "B", Topic.TREES, Difficulty.MEDIUM),
        )

    private class FakeRepository(
        var stored: ProgressData = ProgressData(),
        var version: String? = null,
    ) : ProgressRepository {
        val saves = mutableListOf<ProgressData>()
        var nextSaveError: ProgressException? = null
        var loadError: ProgressException? = null
        var tokenError: ProgressException? = null

        override suspend fun load(token: String?): ProgressSnapshot {
            loadError?.let { throw it }
            return ProgressSnapshot(stored, version)
        }

        override suspend fun save(
            data: ProgressData,
            expectedVersion: String?,
            token: String,
            message: String,
        ): String {
            nextSaveError?.let {
                nextSaveError = null
                throw it
            }
            check(expectedVersion == version) { "expected $version but got $expectedVersion" }
            saves += data
            stored = data
            version = "v${saves.size}"
            return version!!
        }

        override suspend fun verifyToken(token: String) {
            tokenError?.let { throw it }
        }
    }

    private class FakeTokenStore(
        var token: String? = null,
    ) : TokenStore {
        override fun read() = token

        override fun write(token: String?) {
            this.token = token
        }
    }

    private fun TestScope.viewModel(
        repository: FakeRepository = FakeRepository(),
        tokens: FakeTokenStore = FakeTokenStore("token"),
    ) = TrackerViewModel(
        repository = repository,
        tokenStore = tokens,
        scope = backgroundScope,
        nowIso = { "2025-01-01T00:00:00Z" },
        catalog = catalog,
        saveDelay = 1.seconds,
    ).also { runCurrent() }

    @Test
    fun loadsEmptyStorageAsRevisionOne() =
        runTest {
            val vm = viewModel()
            val state = vm.state.value
            assertFalse(state.isLoading)
            assertEquals(1, state.currentRevision)
            assertEquals(1, state.selectedRevision)
            assertEquals(listOf(Topic.ARRAYS_AND_HASHING, Topic.TREES), state.sections.map { it.topic })
            assertEquals(0, state.doneCount)
            assertEquals(2, state.totalCount)
            assertTrue(state.canEdit)
        }

    @Test
    fun markDoneUpdatesImmediatelyAndSavesOnceAfterDebounce() =
        runTest {
            val repo = FakeRepository()
            val vm = viewModel(repo)

            vm.setDone("a", true)
            vm.setDone("b", true)
            assertEquals(2, vm.state.value.doneCount)
            assertEquals(SaveStatus.Pending, vm.state.value.saveStatus)
            assertTrue(vm.hasUnsavedChanges)

            advanceTimeBy(1.1.seconds)
            runCurrent()

            assertEquals(1, repo.saves.size)
            assertEquals(
                listOf("a", "b"),
                repo.saves
                    .single()
                    .revisions
                    .single()
                    .completed,
            )
            assertEquals(SaveStatus.Synced, vm.state.value.saveStatus)
            assertFalse(vm.hasUnsavedChanges)
        }

    @Test
    fun withoutTokenEditingOpensConnectDialogAndDoesNotChangeData() =
        runTest {
            val vm = viewModel(tokens = FakeTokenStore(null))
            vm.setDone("a", true)
            assertIs<ConnectState.Open>(vm.state.value.connect)
            assertEquals(0, vm.state.value.doneCount)
            assertFalse(vm.state.value.canEdit)
        }

    @Test
    fun connectStoresVerifiedToken() =
        runTest {
            val tokens = FakeTokenStore(null)
            val vm = viewModel(tokens = tokens)
            vm.openConnect()
            vm.connect("  secret  ")
            runCurrent()
            assertEquals("secret", tokens.token)
            assertTrue(vm.state.value.isConnected)
            assertEquals(ConnectState.Closed, vm.state.value.connect)
        }

    @Test
    fun connectShowsErrorForRejectedToken() =
        runTest {
            val repo = FakeRepository().apply { tokenError = ProgressException.Unauthorized("nope") }
            val tokens = FakeTokenStore(null)
            val vm = viewModel(repo, tokens)
            vm.connect("bad")
            runCurrent()
            assertNull(tokens.token)
            assertEquals("nope", (vm.state.value.connect as ConnectState.Open).error)
        }

    @Test
    fun startNewRevisionResetsAndSavesImmediately() =
        runTest {
            val repo = FakeRepository(ProgressData(revisions = listOf(Revision(1, "2024-12-01T00:00:00Z", listOf("a")))), "v0")
            val vm = viewModel(repo)
            assertEquals(1, vm.state.value.doneCount)

            vm.startNewRevision()
            runCurrent()

            assertEquals(2, vm.state.value.currentRevision)
            assertEquals(0, vm.state.value.doneCount)
            assertEquals(listOf(1, 2), repo.stored.revisions.map { it.number })
            assertEquals(listOf("a"), repo.stored.revisions[0].completed)
            assertEquals(
                listOf(1, 0),
                vm.state.value.revisions
                    .map { it.doneCount },
            )
        }

    @Test
    fun pastRevisionIsReadOnly() =
        runTest {
            val repo =
                FakeRepository(
                    ProgressData(revisions = listOf(Revision(1, "2024-12-01T00:00:00Z", listOf("a")), Revision(2, "2025-01-01T00:00:00Z"))),
                    "v0",
                )
            val vm = viewModel(repo)
            vm.selectRevision(1)
            assertFalse(vm.state.value.isViewingCurrent)
            assertEquals(1, vm.state.value.doneCount)

            vm.setDone("b", true)
            advanceTimeBy(2.seconds)
            runCurrent()

            assertTrue(repo.saves.isEmpty())
        }

    @Test
    fun saveFailureCanBeRetried() =
        runTest {
            val repo = FakeRepository().apply { nextSaveError = ProgressException.Network(RuntimeException("x")) }
            val vm = viewModel(repo)
            vm.setDone("a", true)
            advanceTimeBy(1.1.seconds)
            runCurrent()
            assertIs<SaveStatus.Failed>(vm.state.value.saveStatus)
            assertTrue(vm.hasUnsavedChanges)

            vm.retrySave()
            runCurrent()
            assertEquals(SaveStatus.Synced, vm.state.value.saveStatus)
            assertEquals(1, repo.saves.size)
        }

    @Test
    fun conflictReloadsLatestDataAndShowsNotice() =
        runTest {
            val repo = FakeRepository()
            val vm = viewModel(repo)
            repo.stored = ProgressData(revisions = listOf(Revision(1, "2025-01-01T00:00:00Z", listOf("b"))))
            repo.version = "remote"
            repo.nextSaveError = ProgressException.Conflict()

            vm.setDone("a", true)
            advanceTimeBy(1.1.seconds)
            runCurrent()

            assertNotNull(vm.state.value.notice)
            assertEquals(
                listOf(false, true),
                vm.state.value.sections
                    .flatMap { it.items }
                    .map { it.isDone },
            )
            assertFalse(vm.hasUnsavedChanges)
        }

    @Test
    fun loadErrorIsShownAndRetryable() =
        runTest {
            val repo = FakeRepository().apply { loadError = ProgressException.RateLimited() }
            val vm = viewModel(repo)
            assertNotNull(vm.state.value.loadError)
            assertFalse(vm.state.value.canEdit)

            repo.loadError = null
            vm.load()
            runCurrent()
            assertNull(vm.state.value.loadError)
        }
}
