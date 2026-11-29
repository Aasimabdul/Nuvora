package com.simbuild.nuvora

import kotlin.random.Random

/** Outcome of asking the queue what should play after the current track. */
sealed interface QueueAdvance {
    /** Play [track]. [newShuffleRound] is true when every track was heard and a fresh shuffle round starts. */
    data class Play(val track: MusicTrack, val newShuffleRound: Boolean = false) : QueueAdvance

    /** The queue ran out but the source can supply more tracks; the caller should load the next page. */
    data object NeedMore : QueueAdvance

    /** Nothing left to play: the queue is exhausted and the source has no more tracks. */
    data object Exhausted : QueueAdvance
}

/**
 * Pure queue-advance rules, kept free of Android types so they can be unit tested.
 * The queue is a snapshot of the current feed; running out of it is not the same as running out of
 * music, so [canLoadMore] lets the caller distinguish "load the next page" from "everything played".
 */
object PlaybackQueue {
    /** Automatic skips after consecutive playback failures before playback stops, so a dead source cannot loop forever. */
    const val MAX_CONSECUTIVE_FAILURES = 3

    fun shouldAutoSkipAfterFailure(consecutiveFailures: Int): Boolean =
        consecutiveFailures in 1..MAX_CONSECUTIVE_FAILURES

    fun advance(
        queue: List<MusicTrack>,
        currentId: String?,
        repeatAll: Boolean,
        shuffle: Boolean,
        canLoadMore: Boolean,
        shufflePlayed: Set<String> = emptySet(),
        random: Random = Random.Default
    ): QueueAdvance {
        if (queue.isEmpty()) return QueueAdvance.Exhausted
        if (shuffle && queue.size > 1) {
            val unplayed = queue.filter { it.id != currentId && it.id !in shufflePlayed }
            if (unplayed.isNotEmpty()) return QueueAdvance.Play(unplayed.random(random))
            if (canLoadMore) return QueueAdvance.NeedMore
            if (repeatAll) {
                val others = queue.filter { it.id != currentId }
                return QueueAdvance.Play(others.random(random), newShuffleRound = true)
            }
            return QueueAdvance.Exhausted
        }
        val index = queue.indexOfFirst { it.id == currentId }
        if (index < 0) return QueueAdvance.Play(queue.first())
        if (index < queue.lastIndex) return QueueAdvance.Play(queue[index + 1])
        return when {
            canLoadMore -> QueueAdvance.NeedMore
            repeatAll -> QueueAdvance.Play(queue.first())
            else -> QueueAdvance.Exhausted
        }
    }
}
