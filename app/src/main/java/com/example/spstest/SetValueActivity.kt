package com.example.spstest

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.spstest.ui.theme.SPSTestTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SetValueActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val index = intent.getIntExtra(parameter_index, -1)
        val currentValue = intent.getStringExtra(parameter_value) ?: ""
        setContent {
            SPSTestTheme {
                SetValueMask(
                    index = index,
                    currentValue = currentValue,
                    settingsRepo = SettingsRepository(this),
                    onResult = { success, message ->
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onCancel = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetValueMask(
    index: Int,
    currentValue: String,
    settingsRepo: SettingsRepository,
    onResult: (success: Boolean, message: String) -> Unit,
    onCancel: () -> Unit
) {
    val settings = remember { settingsRepo.loadSettings() }
    val setting = settings.getOrNull(index)

    if (setting == null) {
        onCancel()
        return
    }

    // Aktuellen Anzeigewert bereinigen (Einheit entfernen)
    val rawValue = currentValue.substringBefore(" ").trim()
        .takeUnless { it == "Keine Verbindung" || it == "Lesefehler" } ?: ""

    var value by remember { mutableStateOf(rawValue) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Wert setzen: ${setting.name}") })
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Typ: ${setting.type}  |  DB${setting.dbnr}.${setting.type.first()}${setting.nr}" +
                            if (setting.type == "Bit") ".${setting.bitNr}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = { input ->
                        value = input
                        isError = !isValidValue(input, setting.type)
                    },
                    isError = isError,
                    label = { Text("Neuer Wert${if (setting.unit.isNotBlank()) " (${setting.unit})" else ""}") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = if (isError) {
                        { Text(validationHint(setting.type)) }
                    } else null
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val success = withContext(Dispatchers.IO) {
                                writeValueToPlc(setting, value, settingsRepo)
                            }
                            onResult(success, if (success) "Wert erfolgreich gesetzt" else "Wert konnte nicht gesetzt werden")
                        }
                    },
                    enabled = !isError && value.isNotBlank(),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Wert setzen")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onCancel,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    colors = ButtonDefaults.outlinedButtonColors()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Abbrechen")
                }
            }
        }
    }
}

private fun isValidValue(value: String, type: String): Boolean {
    if (value.isBlank()) return false
    return when (type) {
        "Integer", "Double Integer", "Byte" -> value.toIntOrNull() != null
        "Real" -> value.toFloatOrNull() != null
        "Bit" -> value == "0" || value == "1" || value == "true" || value == "false"
        else -> false
    }
}

private fun validationHint(type: String): String = when (type) {
    "Integer", "Double Integer" -> "Ganze Zahl erforderlich"
    "Byte" -> "Ganze Zahl (0–255) erforderlich"
    "Real" -> "Dezimalzahl erforderlich"
    "Bit" -> "Erlaubt: 0, 1, true, false"
    else -> "Ungültiger Wert"
}

private fun writeValueToPlc(setting: Setting, value: String, settingsRepo: SettingsRepository): Boolean {
    val repository = SPSManager.repository ?: return false
    val config = settingsRepo.loadConnectionConfig()
    if (!repository.isConnected()) {
        try { repository.connect(config) } catch (e: Exception) { return false }
    }
    return repository.writeValue(setting, value)
}
