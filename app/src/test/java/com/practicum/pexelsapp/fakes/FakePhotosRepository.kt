package com.practicum.pexelsapp.fakes

import androidx.paging.PagingData
import com.practicum.pexelsapp.domain.entity.Photo
import com.practicum.pexelsapp.domain.repository.PhotosRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakePhotosRepository : PhotosRepository {

    var curatedRequests = 0
        private set
    val searchRequests = mutableListOf<String>()
    var photoByIdRequests = 0
        private set

    var featuredCollectionsResult: Result<List<String>> = Result.success(emptyList())
    var photoByIdResult: (Int) -> Result<Photo> = { Result.success(testPhoto(it)) }

    private val bookmarks = MutableStateFlow<Map<Int, Photo>>(emptyMap())
    val bookmarkedIds: Set<Int> get() = bookmarks.value.keys

    fun addBookmark(photo: Photo) = bookmarks.update { it + (photo.id to photo) }

    override fun getCuratedPhotos(): Flow<PagingData<Photo>> {
        curatedRequests++
        return flowOf(PagingData.from(listOf(testPhoto(1))))
    }

    override fun searchPhotos(query: String): Flow<PagingData<Photo>> {
        searchRequests += query
        return flowOf(PagingData.from(listOf(testPhoto(2))))
    }

    override suspend fun getBookmarkedPhotoById(id: Int): Photo? = bookmarks.value[id]

    override suspend fun getFeaturedCollections(): Result<List<String>> = featuredCollectionsResult

    override suspend fun getPhotoById(id: Int): Result<Photo> {
        photoByIdRequests++
        return photoByIdResult(id)
    }

    override fun getBookmarks(): Flow<PagingData<Photo>> =
        bookmarks.map { PagingData.from(it.values.toList()) }

    override suspend fun saveToBookmarks(photo: Photo) = addBookmark(photo)

    override suspend fun deleteFromBookmarks(photo: Photo) = bookmarks.update { it - photo.id }

    override fun isPhotoBookmarked(id: Int): Flow<Boolean> = bookmarks.map { id in it }
}
