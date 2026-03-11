package com.waigiesolutions.proxyhosts.domain.model

data class HostEntry(
    val id: Int = 0,
    val host: String,
    val ip: String,
    val description: String = "",
    val enabled: Boolean = true
)
