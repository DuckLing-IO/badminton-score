package com.badminton.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MatchWithDetails(
    @Embedded val match: MatchRecord,
    @Relation(parentColumn = "teammateId", entityColumn = "id")
    val teammate: Player?,
    @Relation(parentColumn = "opponent1Id", entityColumn = "id")
    val opponent1: Player?,
    @Relation(parentColumn = "opponent2Id", entityColumn = "id")
    val opponent2: Player?
)
