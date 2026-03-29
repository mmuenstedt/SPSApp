package com.example.spstest

import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Mock-Implementierung des PlcRepository für Tests ohne SPS-Verbindung.
 * Generiert realistische, leicht variierende Sensorwerte.
 * Geschriebene Werte werden gespeichert und beim nächsten Lesen zurückgegeben.
 */
class MockPlcRepository : PlcRepository {

    private var connected = true
    private val storedValues = mutableMapOf<String, String>()

    override fun isConnected() = connected

    override fun connect(config: ConnectionConfig) {
        connected = true
    }

    override fun readValue(setting: Setting): String {
        val key = "${setting.type}_${setting.dbnr}_${setting.nr}_${setting.bitNr}"
        return when (setting.type) {
            "Integer" -> {
                val current = storedValues[key]?.toIntOrNull() ?: Random.nextInt(100, 500)
                val next = (current + Random.nextInt(-10, 11)).coerceIn(0, 65535)
                storedValues[key] = next.toString()
                (next * setting.factor).roundToInt().toString()
            }
            "Double Integer" -> {
                val current = storedValues[key]?.toLongOrNull() ?: Random.nextLong(1000, 50000)
                val next = (current + Random.nextLong(-50, 51)).coerceIn(0, 2147483647)
                storedValues[key] = next.toString()
                (next * setting.factor).roundToInt().toString()
            }
            "Real" -> {
                val current = storedValues[key]?.toDoubleOrNull() ?: Random.nextDouble(10.0, 100.0)
                val next = (current + Random.nextDouble(-0.5, 0.5)).coerceIn(0.0, 9999.9)
                storedValues[key] = next.toString()
                String.format(Locale.getDefault(), "%.2f", next * setting.factor)
            }
            "Byte" -> {
                val current = storedValues[key]?.toIntOrNull() ?: Random.nextInt(0, 255)
                val next = (current + Random.nextInt(-2, 3)).coerceIn(0, 255)
                storedValues[key] = next.toString()
                next.toString()
            }
            "Bit" -> {
                storedValues[key] ?: run {
                    val initial = Random.nextBoolean().toString()
                    storedValues[key] = initial
                    initial
                }
            }
            else -> "0"
        }
    }

    override fun writeValue(setting: Setting, value: String): Boolean {
        val key = "${setting.type}_${setting.dbnr}_${setting.nr}_${setting.bitNr}"
        storedValues[key] = value
        return true
    }

    override fun disconnect() {
        connected = false
    }

}
