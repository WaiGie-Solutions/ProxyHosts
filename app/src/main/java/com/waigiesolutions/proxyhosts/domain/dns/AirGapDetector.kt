package com.waigiesolutions.proxyhosts.domain.dns

interface AirGapDetector {
    fun isAirGapped(): Boolean
}
