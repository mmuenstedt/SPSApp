package com.example.spstest

data class ConnectionConfig(
    val host: String = "172.22.15.119",
    val mpiAddress: Int = 2,
    val useMock: Boolean = false,
    val refreshIntervalSeconds: Int = 2
)
