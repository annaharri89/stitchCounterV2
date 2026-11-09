package dev.harrisonsoftware.stitchCounter.domain.model

/**
 * User-selected sort order for projects in the library.
 */
enum class ProjectSortOrder {
    ASCENDING,
    DESCENDING,
    CUSTOM;

    companion object {
        fun fromString(value: String?): ProjectSortOrder =
            entries.find { it.name == value } ?: ASCENDING
    }
}
