package com.pixelgram.desktop.core

import androidx.compose.ui.geometry.Offset
import com.pixelgram.desktop.ui.main.orbitFraction
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackOrbitTest {
    @Test fun progressStartsAtTwelveAndAdvancesClockwise() {
        listOf(Offset(0f, -1f), Offset(1f, 0f), Offset(0f, 1f), Offset(-1f, 0f))
            .forEachIndexed { index, point -> assertEquals(index / 4f, orbitFraction(point), .0001f) }
    }
}
