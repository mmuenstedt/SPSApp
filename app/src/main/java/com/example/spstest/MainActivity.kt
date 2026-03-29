package com.example.spstest

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spstest.ui.theme.SPSTestTheme
import kotlinx.coroutines.launch

const val parameter_index = "INDEX_PARAM"
const val parameter_value = "VALUE_PARAM"

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SPSTestTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel, this)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, context: ComponentActivity) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reloadRepository()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            MainTopBar(
                isAutoRefreshing = uiState.isAutoRefreshing,
                isConnected = uiState.isConnected,
                useMock = uiState.useMock,
                isRefreshing = uiState.isRefreshing,
                onToggleAutoRefresh = { viewModel.toggleAutoRefresh() },
                onAddClick = {
                    context.startActivity(
                        Intent(context, EditSettingActivity::class.java)
                            .putExtra(parameter_index, -1)
                    )
                },
                onMenuClick = {
                    context.startActivity(Intent(context, ConnectionSettingsActivity::class.java))
                }
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { scope.launch { viewModel.refresh() } },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            indicator = {}
        ) {
            if (uiState.items.isEmpty()) {
                EmptyState(onAddClick = {
                    context.startActivity(
                        Intent(context, EditSettingActivity::class.java)
                            .putExtra(parameter_index, -1)
                    )
                })
            } else {
                ItemList(
                    items = uiState.items,
                    onNameClick = { index ->
                        context.startActivity(
                            Intent(context, EditSettingActivity::class.java)
                                .putExtra(parameter_index, index)
                        )
                    },
                    onValueClick = { index ->
                        context.startActivity(
                            Intent(context, SetValueActivity::class.java)
                                .putExtra(parameter_index, index)
                                .putExtra(parameter_value, uiState.items[index].value)
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun EmptyState(onAddClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Keine Einstellungen vorhanden",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tippe auf + um einen Wert hinzuzufügen",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable { onAddClick() }
            )
        }
    }
}

@Composable
fun ItemList(items: List<DataItem>, onNameClick: (Int) -> Unit, onValueClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 12.dp,
            vertical = 8.dp
        ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        itemsIndexed(items) { index, item ->
            DataItemCard(item, index, onNameClick, onValueClick)
        }
    }
}

@Composable
fun DataItemCard(
    item: DataItem,
    index: Int,
    onNameClick: (Int) -> Unit,
    onValueClick: (Int) -> Unit
) {
    val isError = item.value == "Keine Verbindung" || item.value == "Lesefehler"
    androidx.compose.material3.ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNameClick(index) }
                    .padding(end = 12.dp),
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Text(
                text = item.value,
                style = MaterialTheme.typography.titleMedium,
                color = if (isError)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable { onValueClick(index) }
                    .padding(start = 4.dp),
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar(
    isAutoRefreshing: Boolean,
    isConnected: Boolean,
    useMock: Boolean,
    isRefreshing: Boolean,
    onToggleAutoRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "TopBarTransition")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 800, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "RotationAnimation"
    )
    val currentRotation = if (isAutoRefreshing) rotationAngle else 0f

    TopAppBar(
        title = { Text("SPS Control") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        actions = {
            // Verbindungsstatus-Indikator
            Icon(
                imageVector = Icons.Filled.Circle,
                contentDescription = if (isConnected) "Verbunden" else "Getrennt",
                tint = if (isConnected) Color(0xFF4CAF50) else Color(0xFFF44336),
                modifier = Modifier
                    .size(12.dp)
                    .padding(end = 4.dp)
            )
            if (useMock) {
                Badge(
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("MOCK")
                }
            }
            IconButton(onClick = onToggleAutoRefresh) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = if (isAutoRefreshing) "Auto-Refresh stoppen" else "Auto-Refresh starten",
                    modifier = Modifier.rotate(currentRotation)
                )
            }
            IconButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = "Hinzufügen")
            }
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Filled.Menu, contentDescription = "Verbindungseinstellungen")
            }
        }
    )
}
