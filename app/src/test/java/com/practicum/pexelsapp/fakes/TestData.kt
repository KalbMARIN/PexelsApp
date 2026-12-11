package com.practicum.pexelsapp.fakes

import com.practicum.pexelsapp.domain.entity.Photo

fun testPhoto(id: Int = 1) = Photo(
    id = id,
    url = "https://images.pexels.com/$id/large.jpg",
    largeUrl = "https://images.pexels.com/$id/large2x.jpg",
    photographer = "Photographer $id",
    alt = "Photo $id",
    photographerUrl = "https://www.pexels.com/@photographer$id"
)
