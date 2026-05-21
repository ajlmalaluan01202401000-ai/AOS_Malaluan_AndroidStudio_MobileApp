package com.example.notewithpomodorotimer.data

import androidx.room.Embedded
import androidx.room.Relation

data class NoteWithCategory(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity?
)
