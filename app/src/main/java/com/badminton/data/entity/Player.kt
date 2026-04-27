package com.badminton.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class Player(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val gender: Int, // 0=女, 1=男
    val avatarUri: String?, // null=默认, builtin://=内置, file://=自定义
    val isMe: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
