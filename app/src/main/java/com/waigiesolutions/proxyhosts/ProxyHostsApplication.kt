@file:com.waigiesolutions.proxyhosts.util.KoverIgnore

package com.waigiesolutions.proxyhosts

import android.app.Application
import com.waigiesolutions.proxyhosts.util.KoverIgnore
import dagger.hilt.android.HiltAndroidApp

@KoverIgnore
@HiltAndroidApp
class ProxyHostsApplication : Application()
