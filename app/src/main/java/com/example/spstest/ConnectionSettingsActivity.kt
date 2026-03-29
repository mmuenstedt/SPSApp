package com.example.spstest

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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

class ConnectionSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsRepo = SettingsRepository(this)
        val config = settingsRepo.loadConnectionConfig()
        setContent {
            SPSTestTheme {
                ConnectionSettingsMask(
                    initialConfig = config,
                    onSave = { newConfig ->
                        settingsRepo.saveConnectionConfig(newConfig)
                        Toast.makeText(this, "Verbindungseinstellungen gespeichert", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionSettingsMask(
    initialConfig: ConnectionConfig,
    onSave: (ConnectionConfig) -> Unit
) {
    var host by remember { mutableStateOf(initialConfig.host) }
    var mpiAddress by remember { mutableStateOf(initialConfig.mpiAddress.toString()) }
    var useMock by remember { mutableStateOf(initialConfig.useMock) }
    var refreshInterval by remember { mutableStateOf(initialConfig.refreshIntervalSeconds.toString()) }
    var isErrorMpi by remember { mutableStateOf(false) }
    var isErrorInterval by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Verbindungseinstellungen") })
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
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("IP-Adresse / Hostname") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !useMock,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = mpiAddress,
                    onValueChange = {
                        mpiAddress = it
                        isErrorMpi = it.toIntOrNull() == null
                    },
                    isError = isErrorMpi,
                    label = { Text("MPI-Adresse") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !useMock,
                    singleLine = true,
                    supportingText = if (isErrorMpi) {
                        { Text("Bitte eine gültige Zahl eingeben") }
                    } else null
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = refreshInterval,
                    onValueChange = {
                        refreshInterval = it
                        isErrorInterval = it.toIntOrNull()?.let { v -> v < 1 } ?: true
                    },
                    isError = isErrorInterval,
                    label = { Text("Aktualisierungsintervall (Sekunden)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = if (isErrorInterval) {
                        { Text("Mindestens 1 Sekunde") }
                    } else null
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Mock-Modus", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Simuliert SPS-Werte ohne Verbindung",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useMock,
                        onCheckedChange = { useMock = it }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        val mpi = mpiAddress.toIntOrNull() ?: return@Button
                        val interval = refreshInterval.toIntOrNull()?.coerceAtLeast(1) ?: return@Button
                        onSave(
                            ConnectionConfig(
                                host = host.trim(),
                                mpiAddress = mpi,
                                useMock = useMock,
                                refreshIntervalSeconds = interval
                            )
                        )
                    },
                    enabled = !isErrorMpi && !isErrorInterval,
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
            }
        }
    }
}
