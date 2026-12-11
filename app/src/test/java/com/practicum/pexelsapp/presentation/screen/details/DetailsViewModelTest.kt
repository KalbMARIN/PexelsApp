package com.practicum.pexelsapp.presentation.screen.details

import androidx.lifecycle.SavedStateHandle
import com.practicum.pexelsapp.domain.usecase.GetBookmarkedPhotoByIdUseCase
import com.practicum.pexelsapp.domain.usecase.GetPhotoByIdUseCase
import com.practicum.pexelsapp.domain.usecase.IsPhotoBookmarkedUseCase
import com.practicum.pexelsapp.domain.usecase.ToggleBookmarkUseCase
import com.practicum.pexelsapp.fakes.FakePhotosRepository
import com.practicum.pexelsapp.fakes.testPhoto
import com.practicum.pexelsapp.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakePhotosRepository()

    private fun createViewModel(photoId: Int = PHOTO_ID) = DetailsViewModel(
        getPhotoByIdUseCase = GetPhotoByIdUseCase(repository),
        toggleBookmarkUseCase = ToggleBookmarkUseCase(repository),
        getBookmarkedPhotoByIdUseCase = GetBookmarkedPhotoByIdUseCase(repository),
        isPhotoBookmarkedUseCase = IsPhotoBookmarkedUseCase(repository),
        savedStateHandle = SavedStateHandle(mapOf("photoId" to photoId))
    )

    private fun DetailsViewModel.content() = state.value as DetailsState.Content

    @Test
    fun `bookmarked photo is loaded from local storage without network call`() = runTest {
        repository.addBookmark(testPhoto(PHOTO_ID))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.content().isBookmarked)
        assertEquals(PHOTO_ID, viewModel.content().photo.id)
        assertEquals(0, repository.photoByIdRequests)
    }

    @Test
    fun `photo that is not bookmarked is loaded from network`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val content = viewModel.content()
        assertFalse(content.isBookmarked)
        assertEquals("Photographer $PHOTO_ID", content.photo.photographer)
        assertEquals(1, repository.photoByIdRequests)
    }

    @Test
    fun `network failure shows error state`() = runTest {
        repository.photoByIdResult = { Result.failure(IOException("offline")) }

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(DetailsState.Error, viewModel.state.value)
    }

    @Test
    fun `toggling bookmark saves photo and then removes it`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processCommand(DetailsCommand.ToggleBookmark(viewModel.content().photo))
        advanceUntilIdle()

        assertEquals(setOf(PHOTO_ID), repository.bookmarkedIds)
        assertTrue(viewModel.content().isBookmarked)

        viewModel.processCommand(DetailsCommand.ToggleBookmark(viewModel.content().photo))
        advanceUntilIdle()

        assertTrue(repository.bookmarkedIds.isEmpty())
        assertFalse(viewModel.content().isBookmarked)
    }

    @Test
    fun `back command finishes the screen`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processCommand(DetailsCommand.Back)

        assertEquals(DetailsState.Finished, viewModel.state.value)
    }

    private companion object {
        const val PHOTO_ID = 42
    }
}
