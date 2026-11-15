package dev.harrisonsoftware.stitchCounter.domain.model

enum class ProjectSortOrder {
    ASCENDING,
    DESCENDING,
    CUSTOM;

    companion object {
        fun fromString(value: String?): ProjectSortOrder =
            entries.find { it.name == value } ?: ASCENDING
    }
}
