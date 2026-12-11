package com.practicum.pexelsapp.data.repository

import androidx.paging.PagingSource
import com.practicum.pexelsapp.data.dto.CollectionItemDto
import com.practicum.pexelsapp.data.dto.CollectionsResponseDto
import com.practicum.pexelsapp.data.dto.PhotoDto
import com.practicum.pexelsapp.data.dto.PhotosResponseDto
import com.practicum.pexelsapp.data.local.CollectionEntity
import com.practicum.pexelsapp.data.local.PhotoCacheEntity
import com.practicum.pexelsapp.data.local.PhotoEntity
import com.practicum.pexelsapp.data.local.dao.PhotoDao
import com.practicum.pexelsapp.data.remote.PexelsApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PhotosRepositoryImplTest {

    private val api = FakePexelsApi()
    private val dao = FakePhotoDao()
    private val repository = PhotosRepositoryImpl(api, dao)

    @Test
    fun `fresh cached collections are returned without network call`() = runTest {
        dao.collections.value = listOf(CollectionEntity("1", "Cached", System.currentTimeMillis()))

        val result = repository.getFeaturedCollections()

        assertEquals(listOf("Cached"), result.getOrThrow())
        assertEquals(0, api.collectionsRequests)
    }

    @Test
    fun `stale cache is refreshed from network and saved`() = runTest {
        dao.collections.value = listOf(CollectionEntity("1", "Old", timestamp = 0L))
        api.collections = listOf(CollectionItemDto("2", "Fresh"))

        val result = repository.getFeaturedCollections()

        assertEquals(listOf("Fresh"), result.getOrThrow())
        assertEquals(1, api.collectionsRequests)
        assertTrue(dao.collections.value.any { it.title == "Fresh" })
    }

    @Test
    fun `network error falls back to stale cache`() = runTest {
        dao.collections.value = listOf(CollectionEntity("1", "Old", timestamp = 0L))
        api.error = IOException("offline")

        val result = repository.getFeaturedCollections()

        assertEquals(listOf("Old"), result.getOrThrow())
    }

    @Test
    fun `network error without cache returns failure`() = runTest {
        api.error = IOException("offline")

        val result = repository.getFeaturedCollections()

        assertTrue(result.exceptionOrNull() is IOException)
    }

    private class FakePexelsApi : PexelsApi {
        var collections: List<CollectionItemDto> = emptyList()
        var error: Exception? = null
        var collectionsRequests = 0
            private set

        override suspend fun getFeaturedCollections(perPage: Int): CollectionsResponseDto {
            collectionsRequests++
            error?.let { throw it }
            return CollectionsResponseDto(collections)
        }

        override suspend fun getCuratedPhotos(page: Int, perPage: Int): PhotosResponseDto =
            throw UnsupportedOperationException()

        override suspend fun searchPhotos(query: String, page: Int, perPage: Int): PhotosResponseDto =
            throw UnsupportedOperationException()

        override suspend fun getPhotoById(id: Int): PhotoDto =
            throw UnsupportedOperationException()
    }

    private class FakePhotoDao : PhotoDao {
        val collections = MutableStateFlow<List<CollectionEntity>>(emptyList())

        override suspend fun insertCollections(collections: List<CollectionEntity>) {
            this.collections.update { current ->
                (current.associateBy { it.id } + collections.associateBy { it.id }).values.toList()
            }
        }

        override fun getAllCollections(): Flow<List<CollectionEntity>> = collections

        override suspend fun insertPhoto(photo: PhotoEntity) = Unit
        override suspend fun deletePhoto(photo: PhotoEntity) = Unit
        override fun getAllBookmarksPagingSource(): PagingSource<Int, PhotoEntity> =
            throw UnsupportedOperationException()
        override fun isPhotoBookmarked(id: Int): Flow<Boolean> = MutableStateFlow(false)
        override suspend fun getLatestCachedPhoto(): PhotoCacheEntity? = null
        override suspend fun getPhotoById(id: Int): PhotoEntity? = null
        override suspend fun insertCachedPhotos(photos: List<PhotoCacheEntity>) = Unit
        override suspend fun getAllCachedPhotos(): List<PhotoCacheEntity> = emptyList()
        override suspend fun clearCache() = Unit
    }
}
