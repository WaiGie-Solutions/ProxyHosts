package com.waigiesolutions.proxyhosts.domain.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VpnStatusRepositoryTest {

    private lateinit var repository: VpnStatusRepository

    @Before
    fun setUp() {
        repository = VpnStatusRepository()
    }

    @Test
    fun `isVpnActive initially false`() {
        assertFalse(repository.isVpnActive.value)
    }

    @Test
    fun `setVpnActive updates isVpnActive`() {
        repository.setVpnActive(true)
        assertTrue(repository.isVpnActive.value)
        
        repository.setVpnActive(false)
        assertFalse(repository.isVpnActive.value)
    }
}
