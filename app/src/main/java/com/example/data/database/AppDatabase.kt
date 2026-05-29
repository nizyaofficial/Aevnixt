package com.example.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.models.LocalCall
import com.example.data.models.LocalChat
import com.example.data.models.LocalMessage
import com.example.data.models.LocalUser

@Database(
    entities = [LocalUser::class, LocalChat::class, LocalMessage::class, LocalCall::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun callDao(): CallDao
}
