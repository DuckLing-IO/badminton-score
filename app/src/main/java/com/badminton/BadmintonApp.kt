package com.badminton

import android.app.Application
import android.content.Context
import com.badminton.data.AppDatabase
import com.badminton.data.entity.Player
import com.badminton.data.repository.BadmintonRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BadmintonApp : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: BadmintonRepository

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        repository = BadmintonRepository(
            database.playerDao(),
            database.matchRecordDao(),
            database.setRecordDao()
        )

        // 首次启动自动创建默认用户"我"
        CoroutineScope(Dispatchers.IO).launch {
            if (database.playerDao().getMe() == null) {
                database.playerDao().insert(
                    Player(
                        id = 0,
                        name = "我",
                        gender = 1,
                        avatarUri = null,
                        isMe = true
                    )
                )
            }
        }
    }

    companion object {
        fun getApp(context: Context): BadmintonApp {
            return context.applicationContext as BadmintonApp
        }
    }
}
