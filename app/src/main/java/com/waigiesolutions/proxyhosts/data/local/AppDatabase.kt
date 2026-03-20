package com.waigiesolutions.proxyhosts.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.waigiesolutions.proxyhosts.data.local.dao.HostEntryDao
import com.waigiesolutions.proxyhosts.data.local.entity.HostEntryEntity

@Database(entities = [HostEntryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hostEntryDao(): HostEntryDao
}
