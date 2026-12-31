package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class AttemptWithComponents(
    @Embedded val attempt: CourseAttemptEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "attemptId",
    )
    val components: List<ComponentScoreEntity> = emptyList(),
)

data class ComponentInput(
    val name: String,
    val weightPercent: Double,
    val score10: Double,
)
