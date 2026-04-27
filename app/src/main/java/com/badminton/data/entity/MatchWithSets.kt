package com.badminton.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MatchWithSets(
    @Embedded val match: MatchRecord,
    @Relation(parentColumn = "id", entityColumn = "matchId")
    val sets: List<SetRecord>
)
