package com.example.spstest

import android.util.Log
import java.io.IOException
import java.util.Locale
import kotlin.math.roundToInt

class RealPlcRepository : PlcRepository {

    private val communication = Communication()

    override fun isConnected() = communication.hasConnection()

    override fun connect(config: ConnectionConfig) {
        communication.connect(config.host, config.mpiAddress.toByte())
    }

    override fun readValue(setting: Setting): String {
        return when (setting.type) {
            "Integer" -> (communication.GetDBW(setting.nr, setting.dbnr) * setting.factor).roundToInt().toString()
            "Real" -> String.format(Locale.getDefault(), "%.2f", communication.GetDBR(setting.nr, setting.dbnr) * setting.factor)
            "Double Integer" -> (communication.GetDBD(setting.nr, setting.dbnr) * setting.factor).roundToInt().toString()
            "Byte" -> (communication.GetDBB(setting.nr, setting.dbnr) * setting.factor).roundToInt().toString()
            "Bit" -> communication.GetDBX(setting.nr, setting.dbnr, setting.bitNr).toString()
            else -> "?"
        }
    }

    override fun writeValue(setting: Setting, value: String): Boolean {
        return communication.setValue(setting.type, setting.nr, setting.dbnr, setting.bitNr, value)
    }

    override fun disconnect() {
        try {
            communication.closeConnection()
        } catch (e: IOException) {
            Log.w("RealPlcRepository", "Fehler beim Schließen der Verbindung", e)
        }
    }
}
