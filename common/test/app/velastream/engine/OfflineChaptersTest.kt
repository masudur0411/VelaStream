package app.velastream.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineChaptersTest {
    @Test
    fun generatesChaptersFromLongTranscriptWithoutApiKey() {
        val lines = listOf(
            Vtt.Line(0L, 4_000L, "Welcome back everyone to this hardware review"),
            Vtt.Line(4_500L, 12_000L, "Today we look at the new phone display and speakers"),
            Vtt.Line(30_000L, 38_000L, "First let's talk about the camera sensor quality"),
            Vtt.Line(40_000L, 55_000L, "Low light photos look very sharp and detailed"),
            Vtt.Line(95_000L, 102_000L, "Next moving on to battery life and charging speed"),
            Vtt.Line(103_000L, 120_000L, "It easily lasts two full days of heavy streaming"),
            Vtt.Line(160_000L, 170_000L, "Finally in conclusion should you buy this device"),
            Vtt.Line(171_000L, 195_000L, "For the price it is a solid upgrade"),
        )
        val ch = AiAssist.offlineChapters("Phone Review", lines)
        assertTrue("Expected at least 3 chapters, got ${ch.size}", ch.size >= 3)
        assertEquals(0L, ch.first().first)
        assertTrue(ch.zipWithNext().all { (a, b) -> a.first < b.first })
    }

    @Test
    fun skipsTooShortVideos() {
        val lines = listOf(
            Vtt.Line(0L, 3_000L, "Quick short clip"),
            Vtt.Line(3_500L, 8_000L, "Nothing else here"),
        )
        assertTrue(AiAssist.offlineChapters("Short", lines).isEmpty())
    }
}
