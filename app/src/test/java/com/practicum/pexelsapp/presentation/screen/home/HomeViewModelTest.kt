package com.practicum.pexelsapp.presentation.screen.home

import com.practicum.pexelsapp.domain.usecase.GetCuratedPhotosUseCase
import com.practicum.pexelsapp.domain.usecase.GetFeaturedCollectionsUseCase
import com.practicum.pexelsapp.domain.usecase.SearchPhotosUseCase
import com.practicum.pexelsapp.fakes.FakePhotosRepository
import com.practicum.pexelsapp.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakePhotosRepository()

    private fun createViewModel() = HomeViewModel(
        getCuratedPhotosUseCase = GetCuratedPhotosUseCase(repository),
        getFeaturedCollectionsUseCase = GetFeaturedCollectionsUseCase(repository),
        searchPhotosUseCase = SearchPhotosUseCase(repository)
    )

    /**
     * advanceUntilIdle() ignores work started in backgroundScope, where the collectors live,
     * so move virtual time past the search debounce explicitly.
     */
    private fun TestScope.settle() {
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)
        runCurrent()
    }

    private fun TestScope.collectPhotos(viewModel: HomeViewModel) {
        backgroundScope.launch { viewModel.photos.collect {} }
    }

    @Test
    fun `empty query loads curated photos and marks screen as ready`() = runTest {
        val viewModel = createViewModel()
        collectPhotos(viewModel)
        assertFalse(viewModel.state.value.isReady)

        settle()

        assertEquals(1, repository.curatedRequests)
        assertTrue(repository.searchRequests.isEmpty())
        assertTrue(viewModel.state.value.isReady)
    }

    @Test
    fun `fast typing triggers a single search after debounce`() = runTest {
        val viewModel = createViewModel()
        collectPhotos(viewModel)
        settle()

        viewModel.processCommand(HomeCommand.SearchQueryChanged("c"))
        advanceTimeBy(100)
        viewModel.processCommand(HomeCommand.SearchQueryChanged("ca"))
        advanceTimeBy(100)
        viewModel.processCommand(HomeCommand.SearchQueryChanged("cat"))
        advanceTimeBy(SEARCH_DEBOUNCE_MS - 1)
        runCurrent()

        assertTrue("search must not start before debounce", repository.searchRequests.isEmpty())

        advanceTimeBy(2)
        runCurrent()

        assertEquals(listOf("cat"), repository.searchRequests)
    }

    @Test
    fun `same query is not requested twice and clearing it returns to curated`() = runTest {
        val viewModel = createViewModel()
        collectPhotos(viewModel)
        settle()

        viewModel.processCommand(HomeCommand.SearchQueryChanged("cat"))
        settle()
        viewModel.processCommand(HomeCommand.CategoryClicked("cat"))
        settle()
        viewModel.processCommand(HomeCommand.SearchQueryChanged(""))
        settle()

        assertEquals(listOf("cat"), repository.searchRequests)
        assertEquals(2, repository.curatedRequests)
    }

    @Test
    fun `selected category is moved to the front of the list`() = runTest {
        repository.featuredCollectionsResult = Result.success(listOf("Nature", "Cats", "Cars"))
        val viewModel = createViewModel()
        backgroundScope.launch { viewModel.displayCategories.collect {} }
        settle()

        assertEquals(listOf("Nature", "Cats", "Cars"), viewModel.displayCategories.value)

        viewModel.processCommand(HomeCommand.CategoryClicked("cats"))
        settle()

        assertEquals(listOf("Cats", "Nature", "Cars"), viewModel.displayCategories.value)
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 500L
    }
}
