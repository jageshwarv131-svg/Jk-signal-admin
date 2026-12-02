package com.example.ui.floating

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.AdminRepository
import com.example.model.AppSettings
import com.example.model.Profile
import com.example.model.Signal
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun FloatingAdminPanel(
    repository: AdminRepository,
    isExpanded: Boolean,
    onToggleExpand: (Boolean) -> Unit,
    onCloseService: () -> Unit,
    onDrag: (Int, Int) -> Unit
) {
    val scope = rememberCoroutineScope()

    // Data states
    var profiles by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var signals by remember { mutableStateOf<List<Signal>>(emptyList()) }
    var appSettings by remember { mutableStateOf<AppSettings?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Active tab in expanded mode: 0: Dashboard, 1: Signals, 2: Users, 3: Settings
    var selectedTab by remember { mutableStateOf(0) }

    // Signal form inputs
    var betTimeInput by remember { mutableStateOf("01:30") }
    var cashoutInput by remember { mutableStateOf("2.50") }

    // Settings form inputs
    var regUrlInput by remember { mutableStateOf("") }
    var gameLoginUrlInput by remember { mutableStateOf("") }

    // User search query
    var searchQuery by remember { mutableStateOf("") }

    fun loadData() {
        scope.launch {
            isLoading = true
            statusMessage = null
            val pRes = repository.fetchProfiles()
            if (pRes.isSuccess) profiles = pRes.getOrDefault(emptyList())

            val sRes = repository.fetchSignals()
            if (sRes.isSuccess) signals = sRes.getOrDefault(emptyList())

            val setRes = repository.fetchAppSettings()
            if (setRes.isSuccess) {
                appSettings = setRes.getOrNull()
                appSettings?.let {
                    regUrlInput = it.registrationUrl
                    gameLoginUrlInput = it.gameLoginUrl ?: ""
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            loadData()
        }
    }

    if (!isExpanded) {
        // Minimized Floating Bubble
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    Brush.linearGradient(listOf(NeonPurple, NeonPink)),
                    shape = CircleShape
                )
                .border(2.dp, CyanHighlight, CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onToggleExpand(true) })
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x.toInt(), dragAmount.y.toInt())
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "JK",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(SuccessGreen, CircleShape)
                )
            }
        }
    } else {
        // Expanded Admin Dashboard Panel
        Card(
            modifier = Modifier
                .width(360.dp)
                .height(540.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkSurfaceElevated)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onDrag(dragAmount.x.toInt(), dragAmount.y.toInt())
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(NeonPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("JK", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "JK ADMIN",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = repository.adminEmail ?: "Admin",
                                color = CyanHighlight,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleExpand(false) },
                            color = CyanHighlight.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minimize", tint = CyanHighlight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Min", color = CyanHighlight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onCloseService, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = ErrorRed)
                        }
                    }
                }

                // Navigation Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DarkBackground,
                    contentColor = CyanHighlight,
                    edgePadding = 8.dp
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Dashboard", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Signals", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Users", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Settings", fontSize = 12.sp) }
                    )
                }

                // Status banner if any
                if (statusMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonPurple.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = statusMessage!!,
                            color = CyanHighlight,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Tab Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(12.dp)
                ) {
                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = NeonPurple)
                        }
                    } else {
                        when (selectedTab) {
                            0 -> DashboardTab(profiles, signals, appSettings, onRefresh = { loadData() })
                            1 -> SignalsTab(
                                signals = signals,
                                betTimeInput = betTimeInput,
                                onBetTimeChange = { betTimeInput = it },
                                cashoutInput = cashoutInput,
                                onCashoutChange = { cashoutInput = it },
                                onPublish = { time, cash ->
                                    scope.launch {
                                        isLoading = true
                                        val res = repository.publishSignal(time, cash)
                                        if (res.isSuccess) {
                                            statusMessage = "Signal published successfully!"
                                            loadData()
                                        } else {
                                            statusMessage = res.exceptionOrNull()?.message ?: "Publish failed."
                                            isLoading = false
                                        }
                                    }
                                },
                                onDelete = { sigId ->
                                    scope.launch {
                                        isLoading = true
                                        val res = repository.deleteSignal(sigId)
                                        if (res.isSuccess) {
                                            statusMessage = "Signal deleted."
                                            loadData()
                                        } else {
                                            statusMessage = res.exceptionOrNull()?.message ?: "Delete failed."
                                            isLoading = false
                                        }
                                    }
                                },
                                onExpire = { sigId ->
                                    scope.launch {
                                        isLoading = true
                                        val res = repository.updateSignalStatus(sigId, "expired")
                                        if (res.isSuccess) {
                                            statusMessage = "Signal marked expired."
                                            loadData()
                                        } else {
                                            statusMessage = res.exceptionOrNull()?.message ?: "Update failed."
                                            isLoading = false
                                        }
                                    }
                                }
                            )
                            2 -> UsersTab(profiles = profiles, query = searchQuery, onQueryChange = { searchQuery = it })
                            3 -> SettingsTab(
                                regUrl = regUrlInput,
                                onRegUrlChange = { regUrlInput = it },
                                gameUrl = gameLoginUrlInput,
                                onGameUrlChange = { gameLoginUrlInput = it },
                                onSave = { reg, game ->
                                    scope.launch {
                                        isLoading = true
                                        val res = repository.updateAppSettings(reg, game)
                                        if (res.isSuccess) {
                                            statusMessage = "App settings updated successfully!"
                                            loadData()
                                        } else {
                                            statusMessage = res.exceptionOrNull()?.message ?: "Update failed."
                                            isLoading = false
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardTab(
    profiles: List<Profile>,
    signals: List<Signal>,
    settings: AppSettings?,
    onRefresh: () -> Unit
) {
    val activeCount = signals.count { it.status.lowercase() == "active" }
    val expiredCount = signals.count { it.status.lowercase() == "expired" }
    val latest = signals.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Live System Metrics", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                IconButton(onClick = onRefresh, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = CyanHighlight)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Total Users", "${profiles.size}", NeonPurple, Modifier.weight(1f))
                MetricCard("Active Signals", "$activeCount", SuccessGreen, Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Expired Signals", "$expiredCount", TextSecondary, Modifier.weight(1f))
                MetricCard("Total Signals", "${signals.size}", NeonPink, Modifier.weight(1f))
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Latest Signal Status", color = CyanHighlight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    if (latest != null) {
                        Text("Bet Time: ${latest.betTime}", color = TextPrimary, fontSize = 13.sp)
                        Text("Multiplier: ${latest.cashout}x", color = SuccessGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Status: ${latest.status.uppercase()}", color = if (latest.status == "active") SuccessGreen else TextSecondary, fontSize = 11.sp)
                    } else {
                        Text("No signals found in database.", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Connected App Settings", color = CyanHighlight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Reg URL: ${settings?.registrationUrl ?: "Not set"}", color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                    Text("Game URL: ${settings?.gameLoginUrl ?: "Not set"}", color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkBackground)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SignalsTab(
    signals: List<Signal>,
    betTimeInput: String,
    onBetTimeChange: (String) -> Unit,
    cashoutInput: String,
    onCashoutChange: (String) -> Unit,
    onPublish: (String, Double) -> Unit,
    onDelete: (String) -> Unit,
    onExpire: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = DarkBackground)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Publish New Signal", color = CyanHighlight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = betTimeInput,
                        onValueChange = onBetTimeChange,
                        label = { Text("Bet Time (e.g. 01:30)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cashoutInput,
                        onValueChange = onCashoutChange,
                        label = { Text("Cashout Multiplier (e.g. 2.50)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val cash = cashoutInput.toDoubleOrNull() ?: 2.0
                            onPublish(betTimeInput, cash)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                    ) {
                        Text("PUBLISH SIGNAL", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Signal History & Management", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        items(signals) { sig ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Time: ${sig.betTime} | Cashout: ${sig.cashout}x", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Status: ${sig.status.uppercase()}", color = if (sig.status == "active") SuccessGreen else TextSecondary, fontSize = 10.sp)
                    }
                    Row {
                        if (sig.status == "active" && sig.id != null) {
                            TextButton(onClick = { onExpire(sig.id) }) {
                                Text("Expire", color = Color.Yellow, fontSize = 11.sp)
                            }
                        }
                        if (sig.id != null) {
                            IconButton(onClick = { onDelete(sig.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UsersTab(profiles: List<Profile>, query: String, onQueryChange: (String) -> Unit) {
    val filtered = profiles.filter {
        (it.email?.contains(query, ignoreCase = true) == true) ||
        it.id.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Search User by Email or ID") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Total Registered: ${profiles.size}", color = CyanHighlight, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered) { user ->
                Card(colors = CardDefaults.cardColors(containerColor = DarkBackground)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(user.email ?: "No Email", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("ID: ${user.id.take(12)}...", color = TextSecondary, fontSize = 10.sp)
                        Text("Role: ${user.role ?: "user"}", color = if (user.role == "admin") NeonPink else CyanHighlight, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTab(
    regUrl: String,
    onRegUrlChange: (String) -> Unit,
    gameUrl: String,
    onGameUrlChange: (String) -> Unit,
    onSave: (String, String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("App Settings (public.app_settings)", color = CyanHighlight, fontSize = 13.sp, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = regUrl,
            onValueChange = onRegUrlChange,
            label = { Text("Registration URL") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = gameUrl,
            onValueChange = onGameUrlChange,
            label = { Text("Game Login URL") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onSave(regUrl, gameUrl) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
        ) {
            Text("SAVE SETTINGS TO SUPABASE", fontWeight = FontWeight.Bold)
        }
    }
}
