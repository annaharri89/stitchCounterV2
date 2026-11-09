package dev.harrisonsoftware.stitchCounter.domain.model

enum class ProjectMoveDirection(val indexOffset: Int) {
    UP(-1),
    DOWN(1)
}
