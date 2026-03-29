package com.example.spstest

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.spstest.ui.theme.SPSTestTheme

class EditSettingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val index = intent.getIntExtra(parameter_index, -1)
        setContent {
            SPSTestTheme {
                SettingMask(index, SettingsRepository(this), onFinish = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingMask(index: Int, settingsRepo: SettingsRepository, onFinish: () -> Unit) {
    val settings = remember { settingsRepo.loadSettings().toMutableList() }

    val initial: Setting = if (index >= 0 && index < settings.size) {
        settings[index]
    } else {
        Setting(name = "", type = "Integer", nr = 0, dbnr = 0, unit = "", factor = 1.0, bitNr = 0)
    }

    var name by remember { mutableStateOf(initial.name) }
    var type by remember { mutableStateOf(initial.type) }
    var nr by remember { mutableStateOf(initial.nr.toString()) }
    var dbnr by remember { mutableStateOf(initial.dbnr.toString()) }
    var unit by remember { mutableStateOf(initial.unit) }
    var factor by remember { mutableStateOf(initial.factor.toString()) }
    var bitNr by remember { mutableStateOf(initial.bitNr.toString()) }

    var isErrorNr by remember { mutableStateOf(false) }
    var isErrorDbnr by remember { mutableStateOf(false) }
    var isErrorFactor by remember { mutableStateOf(false) }
    var isErrorBitNr by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val typeOptions = listOf("Double Integer", "Integer", "Real", "Byte", "Bit")
    val isBitType = type == "Bit"

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (index >= 0) "Einstellung bearbeiten" else "Neue Einstellung") })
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
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name des Wertes") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Typ-Dropdown
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { dropdownExpanded = true }
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = type, color = MaterialTheme.colorScheme.onSurface)
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Typ auswählen")
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        typeOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    type = option
                                    dropdownExpanded = false
                                    isErrorFactor = false
                                    isErrorBitNr = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nr,
                    onValueChange = {
                        nr = it
                        isErrorNr = it.toIntOrNull() == null
                    },
                    isError = isErrorNr,
                    label = { Text("Nr") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = if (isErrorNr) {
                        { Text("Ganze Zahl erforderlich") }
                    } else null
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = dbnr,
                    onValueChange = {
                        dbnr = it
                        isErrorDbnr = it.toIntOrNull() == null
                    },
                    isError = isErrorDbnr,
                    label = { Text("DBNr") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = if (isErrorDbnr) {
                        { Text("Ganze Zahl erforderlich") }
                    } else null
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Einheit") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Faktor-Feld nur für Nicht-Bit-Typen
                if (!isBitType) {
                    OutlinedTextField(
                        value = factor,
                        onValueChange = {
                            factor = it
                            isErrorFactor = it.toDoubleOrNull() == null
                        },
                        isError = isErrorFactor,
                        label = { Text("Faktor") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        supportingText = if (isErrorFactor) {
                            { Text("Dezimalzahl erforderlich") }
                        } else null
                    )
                } else {
                    // Bit-Nummer-Feld nur für Bit-Typ
                    OutlinedTextField(
                        value = bitNr,
                        onValueChange = {
                            bitNr = it
                            isErrorBitNr = it.toIntOrNull() == null
                        },
                        isError = isErrorBitNr,
                        label = { Text("Bit-Nummer (0–7)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        supportingText = if (isErrorBitNr) {
                            { Text("Ganze Zahl 0–7 erforderlich") }
                        } else null
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                val canSave = !isErrorNr && !isErrorDbnr &&
                        (if (isBitType) !isErrorBitNr else !isErrorFactor) &&
                        nr.toIntOrNull() != null && dbnr.toIntOrNull() != null

                Button(
                    onClick = {
                        val newSetting = Setting(
                            name = name,
                            type = type,
                            nr = nr.toInt(),
                            dbnr = dbnr.toInt(),
                            unit = unit,
                            factor = if (isBitType) 1.0 else factor.toDouble(),
                            bitNr = if (isBitType) bitNr.toInt() else 0
                        )
                        if (index >= 0 && index < settings.size) {
                            settings[index] = newSetting
                        } else {
                            settings.add(newSetting)
                        }
                        settingsRepo.saveSettings(settings)
                        onFinish()
                    },
                    enabled = canSave,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Done,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Speichern")
                }

                if (index >= 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (index < settings.size) {
                                settings.removeAt(index)
                                settingsRepo.saveSettings(settings)
                            }
                            onFinish()
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Löschen")
                    }
                }
            }
        }
    }
}
