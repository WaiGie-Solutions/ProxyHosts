package com.waigiesolutions.proxyhosts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.waigiesolutions.proxyhosts.domain.model.HostEntry

@Entity(tableName = "host_entries")
data class HostEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val host: String,
    val ip: String,
    val description: String,
    val enabled: Boolean
)

fun HostEntryEntity.toDomain() = HostEntry(
    id = id,
    host = host,
    ip = ip,
    description = description,
    enabled = enabled
)

fun HostEntry.toEntity() = HostEntryEntity(
    id = id,
    host = host,
    ip = ip,
    description = description,
    enabled = enabled
)
