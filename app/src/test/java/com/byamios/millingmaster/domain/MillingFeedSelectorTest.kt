package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MillingFeedSelectorTest {
    @Test
    fun manualInputHasHighestPriority() {
        assertEquals(
            0.045,
            MillingFeedSelector.select(
                manualMode = true,
                manualFeedPerTooth = 0.045,
                table628Mode = false,
                table628FeedPerTooth = null,
                referenceTableAvailable = true,
                referenceFeedPerTooth = 0.08,
                estimatesAllowed = true,
                estimatedFeedPerTooth = 0.03
            )!!,
            0.0
        )
    }

    @Test
    fun table628UsesItsExplicitlyEnteredFeed() {
        assertEquals(
            0.06,
            MillingFeedSelector.select(
                manualMode = false,
                manualFeedPerTooth = null,
                table628Mode = true,
                table628FeedPerTooth = 0.06,
                referenceTableAvailable = false,
                referenceFeedPerTooth = null,
                estimatesAllowed = true,
                estimatedFeedPerTooth = 0.03
            )!!,
            0.0
        )
    }

    @Test
    fun referenceTableFeedRemainsAuthoritativeWhenVcEstimateIsAllowed() {
        assertEquals(
            0.12,
            MillingFeedSelector.select(
                manualMode = false,
                manualFeedPerTooth = null,
                table628Mode = false,
                table628FeedPerTooth = null,
                referenceTableAvailable = true,
                referenceFeedPerTooth = 0.12,
                estimatesAllowed = true,
                estimatedFeedPerTooth = 0.04
            )!!,
            0.0
        )
    }

    @Test
    fun missingReferenceCellNeverFallsBackToAnEstimate() {
        assertNull(
            MillingFeedSelector.select(
                manualMode = false,
                manualFeedPerTooth = null,
                table628Mode = false,
                table628FeedPerTooth = null,
                referenceTableAvailable = true,
                referenceFeedPerTooth = null,
                estimatesAllowed = true,
                estimatedFeedPerTooth = 0.04
            )
        )
    }

    @Test
    fun estimateIsUsedOnlyWhenNoApplicableReferenceFeedTableExists() {
        assertEquals(
            0.03,
            MillingFeedSelector.select(
                manualMode = false,
                manualFeedPerTooth = null,
                table628Mode = false,
                table628FeedPerTooth = null,
                referenceTableAvailable = false,
                referenceFeedPerTooth = null,
                estimatesAllowed = true,
                estimatedFeedPerTooth = 0.03
            )!!,
            0.0
        )
    }
}
