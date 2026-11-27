package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val PROJECT_THUMBNAIL_MAX_SIZE = 100.dp
internal val PROJECT_THUMBNAIL_MIN_SIZE = 56.dp

private val PROJECT_ROW_NON_TITLE_WIDTH = 160.dp
private val PROJECT_TITLE_MIN_WIDTH = 116.dp

internal fun projectThumbnailSize(cardWidth: Dp): Dp =
    (cardWidth - PROJECT_ROW_NON_TITLE_WIDTH - PROJECT_TITLE_MIN_WIDTH)
        .coerceIn(PROJECT_THUMBNAIL_MIN_SIZE, PROJECT_THUMBNAIL_MAX_SIZE)
