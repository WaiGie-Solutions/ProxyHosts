package com.waigiesolutions.proxyhosts

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MainActivityDirectTest {

    @Test
    fun `onCreate launches app`() {
        Robolectric.buildActivity(MainActivity::class.java).setup().get()
    }
}
