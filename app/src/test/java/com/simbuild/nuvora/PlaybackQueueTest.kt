package com.simbuild.nuvora

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackQueueTest {
    private fun track(n: Int) = MusicTrack(
        id = "t$n", title = "Track $n", artist = "Artist", artworkUrl = null,
        durationSeconds = 180, permalink = "https://example.com/$n", streamUrl = "https://example.com/$n.mp3"
    )

    private fun queue(size: Int) = (1..size).map(::track)

    @Test
    fun playsEveryTrackInOrderPastTenWithoutAnyFixedLimit() {
        val q = queue(60)
        var current: String? = q.first().id
        val heard = mutableListOf(current!!)
        while (true) {
            val next = PlaybackQueue.advance(q, current, repeatAll = false, shuffle = false, canLoadMore = false)
            if (next !is QueueAdvance.Play) break
            current = next.track.id
            heard += current
        }
        assertEquals(60, heard.size)
        assertEquals(q.map { it.id }, heard)
    }

    @Test
    fun endOfLoadedQueueAsksForMoreWhenSourceHasMorePages() {
        val q = queue(25)
        assertEquals(QueueAdvance.NeedMore, PlaybackQueue.advance(q, "t25", false, false, canLoadMore = true))
        assertEquals(QueueAdvance.Exhausted, PlaybackQueue.advance(q, "t25", false, false, canLoadMore = false))
    }

    @Test
    fun repeatAllWrapsOnlyAfterTheSourceIsExhausted() {
        val q = queue(5)
        assertEquals(QueueAdvance.NeedMore, PlaybackQueue.advance(q, "t5", true, false, canLoadMore = true))
        assertEquals(QueueAdvance.Play(q.first()), PlaybackQueue.advance(q, "t5", true, false, canLoadMore = false))
    }

    @Test
    fun trackMissingFromQueueResumesAtTheStart() {
        val q = queue(3)
        assertEquals(QueueAdvance.Play(q.first()), PlaybackQueue.advance(q, "gone", false, false, false))
    }

    @Test
    fun emptyQueueIsExhausted() {
        assertEquals(QueueAdvance.Exhausted, PlaybackQueue.advance(emptyList(), null, true, false, true))
    }

    @Test
    fun shuffleVisitsEveryTrackOnceBeforeAskingForMoreOrStopping() {
        val q = queue(30)
        val rng = Random(42)
        var current = q.first().id
        val played = mutableSetOf(current)
        repeat(29) {
            val next = PlaybackQueue.advance(q, current, false, true, false, played, rng)
            assertTrue(next is QueueAdvance.Play)
            val id = (next as QueueAdvance.Play).track.id
            assertFalse("repeated $id before the round finished", id in played)
            played += id
            current = id
        }
        assertEquals(30, played.size)
        assertEquals(QueueAdvance.NeedMore, PlaybackQueue.advance(q, current, false, true, true, played, rng))
        assertEquals(QueueAdvance.Exhausted, PlaybackQueue.advance(q, current, false, true, false, played, rng))
        val again = PlaybackQueue.advance(q, current, true, true, false, played, rng) as QueueAdvance.Play
        assertTrue(again.newShuffleRound)
        assertTrue(again.track.id != current)
    }

    @Test
    fun autoSkipAfterFailureIsBounded() {
        assertFalse(PlaybackQueue.shouldAutoSkipAfterFailure(0))
        for (n in 1..PlaybackQueue.MAX_CONSECUTIVE_FAILURES) assertTrue(PlaybackQueue.shouldAutoSkipAfterFailure(n))
        assertFalse(PlaybackQueue.shouldAutoSkipAfterFailure(PlaybackQueue.MAX_CONSECUTIVE_FAILURES + 1))
    }
}
