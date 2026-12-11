package com.practicum.pexelsapp.presentation.mapper

import com.practicum.pexelsapp.fakes.testPhoto
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoUiMapperTest {

    @Test
    fun `domain to ui and back keeps all fields`() {
        val photo = testPhoto(7)

        assertEquals(photo, photo.toUiModel().toDomain())
    }

    @Test
    fun `ui model formats photographer name`() {
        assertEquals("By Photographer 7", testPhoto(7).toUiModel().photographerNameWithPrefix)
    }
}
