package com.maxrave.simpmusic.extension

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ArtworkSeedTest {
    @Test
    fun mutedCoverBeatsSmallSaturatedLogo() {
        val cover = Color(0xFF456C82)
        assertEquals(cover, artworkSeed(listOf(cover to 950, Color.Red to 50)))
    }

    @Test
    fun relatedShadesOutweighOneContrastingSwatch() {
        val blue = Color(0xFF205080)
        val lightBlue = Color(0xFF5080B0)
        assertEquals(blue, artworkSeed(listOf(blue to 35, lightBlue to 28, Color.Yellow to 37)))
    }

    @Test
    fun neutralCoverIgnoresColorNoiseAndGeneratedSwatches() {
        assertEquals(Color.Gray, artworkSeed(listOf(Color.Gray to 99, Color.Red to 1, Color.Green to 0)))
        assertEquals(Color.DarkGray, artworkSeed(emptyList()))
    }

    @Test
    fun blackBordersDoNotReplaceTheCoverHue() {
        val purple = Color(0xFF664488)
        assertEquals(purple, artworkSeed(listOf(Color.Black to 70, purple to 30)))
    }
}
