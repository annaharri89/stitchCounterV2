package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.annotation.StringRes
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder

@StringRes
internal fun ProjectSortOrder.labelResId(): Int = when (this) {
    ProjectSortOrder.ASCENDING -> R.string.sort_ascending_date
    ProjectSortOrder.DESCENDING -> R.string.sort_descending_date
    ProjectSortOrder.CUSTOM -> R.string.sort_custom
}
