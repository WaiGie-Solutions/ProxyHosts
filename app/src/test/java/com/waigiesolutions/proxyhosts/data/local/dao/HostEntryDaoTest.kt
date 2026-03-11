package com.waigiesolutions.proxyhosts.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.waigiesolutions.proxyhosts.data.local.AppDatabase
import com.waigiesolutions.proxyhosts.data.local.entity.HostEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class HostEntryDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: HostEntryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.hostEntryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetAllHostEntries() = runTest {
        val entity = HostEntryEntity(1, "host", "ip", "desc", true)
        dao.insertHostEntry(entity)
        
        val entries = dao.getAllHostEntries().first()
        assertEquals(1, entries.size)
        assertEquals(entity.host, entries[0].host)
    }

    @Test
    fun getHostEntryByHost() = runTest {
        val entity = HostEntryEntity(1, "host", "ip", "desc", true)
        dao.insertHostEntry(entity)
        
        val result = dao.getHostEntryByHost("host")
        assertNotNull(result)
        assertEquals("ip", result?.ip)
        
        val resultNull = dao.getHostEntryByHost("nonexistent")
        assertNull(resultNull)
    }

    @Test
    fun deleteHostEntry() = runTest {
        val entity = HostEntryEntity(1, "host", "ip", "desc", true)
        dao.insertHostEntry(entity)
        
        dao.deleteHostEntry(entity)
        
        val entries = dao.getAllHostEntries().first()
        assertEquals(0, entries.size)
    }
}
