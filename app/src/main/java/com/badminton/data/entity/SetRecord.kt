package com.badminton.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "set_records",
    foreignKeys = [
        ForeignKey(entity = MatchRecord::class, parentColumns = ["id"], childColumns = ["matchId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("matchId")]
)
data class SetRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val matchId: Long,
    val setNumber: Int,
    val myScore: Int,
    val opponentScore: Int,
    val isWin: Boolean
)
