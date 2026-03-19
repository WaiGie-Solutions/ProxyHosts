package com.waigiesolutions.proxyhosts.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.waigiesolutions.proxyhosts.data.local.entity.HostEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HostEntryDao {
    @Query("SELECT * FROM host_entries")
    fun getAllHostEntries(): Flow<List<HostEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHostEntry(entry: HostEntryEntity)

    @Delete
    suspend fun deleteHostEntry(entry: HostEntryEntity)

    @Query("SELECT * FROM host_entries WHERE host = :host LIMIT 1")
    suspend fun getHostEntryByHost(host: String): HostEntryEntity?

    @Query("DELETE FROM host_entries")
    suspend fun deleteAllHostEntries()
}
