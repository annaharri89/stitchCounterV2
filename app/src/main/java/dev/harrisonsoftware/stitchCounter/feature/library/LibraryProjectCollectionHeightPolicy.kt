package dev.harrisonsoftware.stitchCounter.feature.library

internal fun shouldEqualizeLibraryProjectHeights(isLandscape: Boolean): Boolean = isLandscape

internal fun tallestLibraryProjectHeightRememberKey(isMultiSelectMode: Boolean): Boolean =
    isMultiSelectMode
