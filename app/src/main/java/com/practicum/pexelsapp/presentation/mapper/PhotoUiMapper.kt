package com.practicum.pexelsapp.presentation.mapper

import com.practicum.pexelsapp.domain.entity.Photo
import com.practicum.pexelsapp.presentation.model.PhotoUiModel

fun Photo.toUiModel(): PhotoUiModel {
    return PhotoUiModel(
        id = id,
        url = url,
        largeUrl = largeUrl,
        photographer = photographer,
        alt = alt,
        photographerUrl = photographerUrl
    )
}

fun PhotoUiModel.toDomain(): Photo {
    return Photo(
        id = id,
        url = url,
        largeUrl = largeUrl,
        photographer = photographer,
        alt = alt,
        photographerUrl = photographerUrl
    )
}
