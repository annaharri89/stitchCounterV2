package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder

internal class ScrollResetTracker(initialSortOrder: ProjectSortOrder) {
    private var lastSortOrder = initialSortOrder
    private var skipNextReset = false
    private var resetToken = 0

    fun expectSwitchToCustomWithoutReset(currentSortOrder: ProjectSortOrder) {
        if (currentSortOrder != ProjectSortOrder.CUSTOM) skipNextReset = true
    }

    fun resetTokenFor(sortOrder: ProjectSortOrder): Int {
        if (sortOrder != lastSortOrder) {
            lastSortOrder = sortOrder
            if (skipNextReset) skipNextReset = false else resetToken++
        }
        return resetToken
    }
}
