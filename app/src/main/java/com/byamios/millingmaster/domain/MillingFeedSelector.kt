package com.byamios.millingmaster.domain

/**
 * Selects the feed-per-tooth source without silently substituting an estimate
 * for a missing cell in an applicable reference table.
 */
object MillingFeedSelector {
    fun select(
        manualMode: Boolean,
        manualFeedPerTooth: Double?,
        table628Mode: Boolean,
        table628FeedPerTooth: Double?,
        referenceTableAvailable: Boolean,
        referenceFeedPerTooth: Double?,
        estimatesAllowed: Boolean,
        estimatedFeedPerTooth: Double?
    ): Double? = when {
        manualMode -> manualFeedPerTooth
        table628Mode -> table628FeedPerTooth
        referenceTableAvailable -> referenceFeedPerTooth
        estimatesAllowed -> estimatedFeedPerTooth
        else -> null
    }
}
