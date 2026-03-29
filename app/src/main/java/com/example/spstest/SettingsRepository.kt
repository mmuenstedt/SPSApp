package com.example.spstest

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileNotFoundException

class SettingsRepository(private val context: Context) {

    private val fileName = "settings.json"

    fun loadSettings(): List<Setting> {
        val json = loadJson()
        val array = json.getJSONArray("settings")
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val type = obj.getString("type")
            val factor = obj.optDouble("factor", 1.0)
            Setting(
                name = obj.getString("name"),
                type = type,
                nr = obj.getInt("nr"),
                dbnr = obj.getInt("dbnr"),
                unit = obj.optString("unit", ""),
                factor = if (type == "Bit") 1.0 else factor,
                // Rückwärtskompatibel: altes Format speicherte bitNr im factor-Feld
                bitNr = if (type == "Bit") obj.optInt("bitNr", factor.toInt()) else 0
            )
        }
    }

    fun saveSettings(settings: List<Setting>) {
        val json = loadJson()
        val array = JSONArray()
        settings.forEach { s ->
            val obj = JSONObject()
            obj.put("name", s.name)
            obj.put("type", s.type)
            obj.put("nr", s.nr)
            obj.put("dbnr", s.dbnr)
            obj.put("unit", s.unit)
            obj.put("factor", s.factor)
            obj.put("bitNr", s.bitNr)
            array.put(obj)
        }
        json.put("settings", array)
        saveJson(json)
    }

    fun loadConnectionConfig(): ConnectionConfig {
        val json = loadJson()
        if (!json.has("connection")) return ConnectionConfig()
        val conn = json.getJSONObject("connection")
        return ConnectionConfig(
            host = conn.optString("host", "172.22.15.119"),
            mpiAddress = conn.optInt("mpiAddress", 2),
            useMock = conn.optBoolean("useMock", false),
            refreshIntervalSeconds = conn.optInt("refreshIntervalSeconds", 2)
        )
    }

    fun saveConnectionConfig(config: ConnectionConfig) {
        val json = loadJson()
        val conn = JSONObject()
        conn.put("host", config.host)
        conn.put("mpiAddress", config.mpiAddress)
        conn.put("useMock", config.useMock)
        conn.put("refreshIntervalSeconds", config.refreshIntervalSeconds)
        json.put("connection", conn)
        saveJson(json)
    }

    private fun loadJson(): JSONObject {
        val sb = StringBuilder()
        return try {
            context.openFileInput(fileName).use { fis ->
                fis.bufferedReader().useLines { lines -> lines.forEach { sb.append(it) } }
            }
            JSONObject(sb.toString())
        } catch (e: FileNotFoundException) {
            createDefaultJson()
        }
    }

    private fun saveJson(json: JSONObject) {
        context.openFileOutput(fileName, Context.MODE_PRIVATE).use { fos ->
            fos.write(json.toString(2).toByteArray())
        }
    }

    private fun createDefaultJson(): JSONObject {
        val json = JSONObject()
        val example = JSONObject().apply {
            put("name", "Pumpenfrequenz")
            put("type", "Integer")
            put("nr", 0)
            put("dbnr", 10)
            put("unit", "Hz")
            put("factor", 0.9615384615384615)
            put("bitNr", 0)
        }
        json.put("settings", JSONArray().put(example))
        json.put("connection", JSONObject().apply {
            put("host", "172.22.15.119")
            put("mpiAddress", 2)
            put("useMock", false)
        })
        saveJson(json)
        return json
    }
}
