package com.example.spstest

interface PlcRepository {
    fun isConnected(): Boolean
    fun connect(config: ConnectionConfig)
    fun readValue(setting: Setting): String
    fun writeValue(setting: Setting, value: String): Boolean
    fun disconnect()
}
