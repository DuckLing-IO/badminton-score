package com.badminton.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.badminton.data.dao.MatchRecordDao
import com.badminton.data.dao.PlayerDao
import com.badminton.data.dao.SetRecordDao
import com.badminton.data.entity.MatchRecord
import com.badminton.data.entity.Player
import com.badminton.data.entity.SetRecord

@Database(entities = [Player::class, MatchRecord::class, SetRecord::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun matchRecordDao(): MatchRecordDao
    abstract fun setRecordDao(): SetRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "badminton_db"
                )
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
