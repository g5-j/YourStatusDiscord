package com.g5j.yourstatusdiscord.monitoring

data class ForegroundApp(
    val packageName: String,
    val label: String
)

data class ForegroundAppState(
    val current: ForegroundApp? = null,
    val lastDetected: ForegroundApp? = null
)
