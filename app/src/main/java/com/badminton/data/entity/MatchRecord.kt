package com.badminton.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_records",
    foreignKeys = [
        ForeignKey(entity = Player::class, parentColumns = ["id"], childColumns = ["teammateId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Player::class, parentColumns = ["id"], childColumns = ["opponent1Id"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Player::class, parentColumns = ["id"], childColumns = ["opponent2Id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index("teammateId"),
        Index("opponent1Id"),
        Index("opponent2Id"),
        Index("matchDate")
    ]
)
data class MatchRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val matchType: Int, // 0=单打, 1=双打
    val mode: Int, // 0=实时, 1=赛后录入
    val totalSets: Int,
    val targetScore: Int?,
    val teammateId: Long?,
    val opponent1Id: Long,
    val opponent2Id: Long?,
    val mySetWins: Int,
    val opponentSetWins: Int,
    val isWin: Boolean,
    val matchDate: Long,
    val createdAt: Long = System.currentTimeMillis()
)
