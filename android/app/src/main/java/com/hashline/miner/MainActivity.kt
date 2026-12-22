package com.hashline.miner

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URL
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import org.json.JSONArray

private val Background = Color(0xFF090B0F)
private val Panel = Color(0xFF11141A)
private val PanelLine = Color(0xFF252932)
private val Muted = Color(0xFF8D929D)
private val Orange = Color(0xFFFFAD20)
private val Lime = Color(0xFFD8FF43)
private val Green = Color(0xFF56D79A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HashlineTheme {
                HashlineApp()
            }
        }
    }
}

@Composable
private fun HashlineTheme(content: @Composable () -> Unit) {
    androidx.compose.material3.MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            background = Background,
            surface = Panel,
            primary = Orange,
            onPrimary = Background,
            onSurface = Color(0xFFF4F5F7),
        ),
        content = content,
    )
}

private data class MarketData(
    val price: Double = 68280.0,
    val change: Double = 1.82,
    val high: Double = 69110.0,
    val low: Double = 66842.0,
)

@Composable
private fun HashlineApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var market by remember { mutableStateOf(MarketData()) }

    LaunchedEffect(Unit) {
        market = fetchMarketData() ?: market
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            MobileNavigation(selectedTab) { selectedTab = it }
        },
    ) { padding ->
        if (selectedTab == 4) {
            ChatScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding()
                    .padding(16.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Header()
                Spacer(Modifier.height(16.dp))
                CurrentHashrateCard()
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BalanceCard(
                        fiat = market.price * 0.28451,
                        modifier = Modifier.weight(1f),
                    )
                    EarningsCard(modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                MinerCard()
                Spacer(Modifier.height(10.dp))
                MarketCard(market)
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "MINING NETWORK",
                color = Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
            )
            Text(
                text = "Good evening, Alex",
                color = Color(0xFFF4F5F7),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = "Notifications",
                tint = Color(0xFFAEB3BC),
            )
        }
    }
}

@Composable
private fun PanelCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = androidx.compose.foundation.BorderStroke(1.dp, PanelLine),
        content = content,
    )
}

@Composable
private fun CurrentHashrateCard() {
    PanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Current hashrate", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "86.42 TH/s",
                        color = Color(0xFFF4F5F7),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                TrendChip("+4.8%", positive = true)
            }
            Spacer(Modifier.height(12.dp))
            HashrateChart(modifier = Modifier
                .fillMaxWidth()
                .height(82.dp))
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("24h average", color = Muted, fontSize = 9.sp)
                Spacer(Modifier.weight(1f))
                Text("84.19 TH/s", color = Color(0xFFBEC2CA), fontFamily = FontFamily.Monospace, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun HashrateChart(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val points = listOf(0.74f, 0.67f, 0.64f, 0.54f, 0.46f, 0.38f, 0.34f, 0.22f)
        val path = Path()
        val area = Path()
        points.forEachIndexed { index, value ->
            val x = size.width * index / (points.size - 1)
            val y = size.height * value
            if (index == 0) {
                path.moveTo(x, y)
                area.moveTo(x, size.height)
                area.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                area.lineTo(x, y)
            }
        }
        area.lineTo(size.width, size.height)
        area.close()
        drawPath(
            path = area,
            brush = Brush.verticalGradient(
                listOf(Orange.copy(alpha = 0.28f), Orange.copy(alpha = 0.02f)),
            ),
        )
        drawPath(path, color = Orange, style = Stroke(width = 4.dp.toPx()))
    }
}

@Composable
private fun BalanceCard(fiat: Double, modifier: Modifier) {
    PanelCard(modifier = modifier.height(220.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Bitcoin balance", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(18.dp))
            Text(
                "0.28451 BTC",
                color = Color(0xFFF4F5F7),
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(formatUsd(fiat), color = Color(0xFFDFE2E7), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            Spacer(Modifier.height(24.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                Text("Unconfirmed", color = Muted, fontSize = 9.sp)
                Text("0.0081 BTC", color = Color(0xFFF4F5F7), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                Spacer(Modifier.height(10.dp))
                Text("Available", color = Muted, fontSize = 9.sp)
                Text("0.2764 BTC", color = Color(0xFFF4F5F7), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun EarningsCard(modifier: Modifier) {
    PanelCard(modifier = modifier.height(220.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Estimated earnings", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                TrendChip("+2.1%", positive = true)
            }
            Spacer(Modifier.height(12.dp))
            Text("$8.42 / day", color = Color(0xFFF4F5F7), fontFamily = FontFamily.Monospace, fontSize = 20.sp)
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                listOf(42, 58, 50, 72, 64, 82, 92).forEachIndexed { index, height ->
                    val barColor = if (index == 6) Lime else Color(0xFF353942)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((height * 0.9f).dp)
                            .background(barColor, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun MinerCard() {
    PanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("FLEET STATUS", color = Muted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
            Text("Your miners", color = Color(0xFFF4F5F7), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            MinerRow("Asia Rig 01", "Singapore", "42.18")
            MinerRow("Asia Rig 02", "Singapore", "44.24")
        }
    }
}

@Composable
private fun MinerRow(name: String, location: String, rate: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(38.dp)
                .background(Color(0xFF171A20), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Dns, contentDescription = null, tint = Orange)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = Color(0xFFF4F5F7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(location, color = Muted, fontSize = 9.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(6.dp)
                        .background(Green, CircleShape),
                )
                Spacer(Modifier.width(5.dp))
                Text("Online", color = Green, fontSize = 9.sp)
            }
            Text("$rate TH/s", color = Color(0xFFF4F5F7), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MarketCard(market: MarketData) {
    PanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("BTC / USD", color = Muted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatUsd(market.price),
                    color = Color(0xFFF4F5F7),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(8.dp))
                TrendChip("${if (market.change >= 0) "+" else ""}${String.format(Locale.US, "%.2f", market.change)}%", market.change >= 0)
            }
            Spacer(Modifier.height(10.dp))
            MarketChart(modifier = Modifier
                .fillMaxWidth()
                .height(150.dp))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                MarketStat("24h high", formatUsd(market.high), Modifier.weight(1f))
                MarketStat("24h low", formatUsd(market.low), Modifier.weight(1f))
                MarketStat("Market", "Live", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MarketStat(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(label, color = Muted, fontSize = 8.sp)
        Text(value, color = Color(0xFFF4F5F7), fontFamily = FontFamily.Monospace, fontSize = 9.sp)
    }
}

@Composable
private fun MarketChart(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val values = listOf(0.72f, 0.64f, 0.52f, 0.56f, 0.40f, 0.32f, 0.38f, 0.20f)
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = size.width * index / (values.size - 1)
            val y = size.height * value
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawLine(Color(0xFF252932), Offset(0f, size.height * 0.25f), Offset(size.width, size.height * 0.25f), 2f)
        drawLine(Color(0xFF252932), Offset(0f, size.height * 0.55f), Offset(size.width, size.height * 0.55f), 2f)
        drawLine(Color(0xFF252932), Offset(0f, size.height * 0.85f), Offset(size.width, size.height * 0.85f), 2f)
        drawPath(path, color = Lime, style = Stroke(width = 4.dp.toPx()))
    }
}

@Composable
private fun TrendChip(text: String, positive: Boolean) {
    val color = if (positive) Lime else Color(0xFFFF7B72)
    Text(
        text = text,
        color = color,
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp,
        modifier = Modifier
            .background(color.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(horizontal = 7.dp, vertical = 5.dp),
    )
}

private data class NavItem(val label: String, val icon: ImageVector)

@Composable
private fun MobileNavigation(selectedTab: Int, onSelected: (Int) -> Unit) {
    val items = listOf(
        NavItem("Overview", Icons.Rounded.Dashboard),
        NavItem("Miners", Icons.Rounded.Dns),
        NavItem("Wallet", Icons.Rounded.AccountBalanceWallet),
        NavItem("Analytics", Icons.Rounded.Analytics),
        NavItem("ChatGPT", Icons.Rounded.Send),
    )

    NavigationBar(
        containerColor = Panel,
        modifier = Modifier.navigationBarsPadding(),
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onSelected(index) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Orange,
                    selectedTextColor = Orange,
                    indicatorColor = Color(0xFF1B1E23),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted,
                ),
            )
        }
    }
}

private data class ChatMessage(val role: String, val content: String)

@Composable
private fun ChatScreen(modifier: Modifier = Modifier) {
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                "assistant",
                "Ask me about hashrate, miners, wallet totals, or BTC market movements.",
            ),
        )
    }
    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(modifier = modifier) {
        Text(
            text = "ChatGPT",
            color = Color(0xFFF4F5F7),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "HASHLINE ASSISTANT",
            color = Muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages) { message ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    if (message.role == "user") Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .width(280.dp)
                            .background(
                                if (message.role == "user") Orange else Panel,
                                RoundedCornerShape(12.dp),
                            )
                            .padding(12.dp),
                    ) {
                        Text(
                            text = message.content,
                            color =
                                if (message.role == "user") Background
                                else Color(0xFFF4F5F7),
                            fontSize = 13.sp,
                        )
                    }
                    if (message.role == "assistant") Spacer(Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                enabled = !sending,
                maxLines = 4,
                placeholder = { Text("Ask ChatGPT...", color = Muted) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Panel,
                    unfocusedContainerColor = Panel,
                    focusedTextColor = Color(0xFFF4F5F7),
                    unfocusedTextColor = Color(0xFFF4F5F7),
                    focusedIndicatorColor = Orange,
                    unfocusedIndicatorColor = PanelLine,
                ),
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val content = input.trim()
                    if (content.isEmpty() || sending) return@Button
                    input = ""
                    sending = true
                    messages += ChatMessage("user", content)
                    scope.launch {
                        val response = sendChatMessage(messages)
                        messages += ChatMessage(
                            "assistant",
                            response ?: "Chat service unavailable.",
                        )
                        sending = false
                    }
                },
                enabled = !sending && input.trim().isNotEmpty(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    contentColor = Background,
                ),
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send")
            }
        }
    }
}

private suspend fun sendChatMessage(messages: List<ChatMessage>): String? =
    withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject()
            val messageArray = JSONArray()
            messages.filter { it.role != "assistant" || it.content.isNotBlank() }.forEach { message ->
                val item = JSONObject()
                item.put("role", message.role)
                item.put("content", message.content)
                messageArray.put(item)
            }
            payload.put("messages", messageArray)

            val connection = URL(
                "${BuildConfig.CHAT_API_BASE_URL.trimEnd('/')}/api/chat",
            ).openConnection() as java.net.HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 10000
                connection.readTimeout = 60000
                connection.setRequestProperty("Content-Type", "application/json")
                connection.doOutput = true
                connection.outputStream.use {
                    it.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                val stream =
                    if (responseCode in 200..299) connection.inputStream
                    else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
                val json = JSONObject(body)
                if (responseCode in 200..299) json.optString("message").ifBlank { null }
                else json.optString("error", "Chat request failed.")
            } finally {
                connection.disconnect()
            }
        } catch (error: IOException) {
            "Chat service unavailable. Check the server and API URL."
        } catch (error: JSONException) {
            "The chat server returned an invalid response."
        }
    }

private suspend fun fetchMarketData(): MarketData? = withContext(Dispatchers.IO) {
    try {
        val url = URL(
            "https://api.coingecko.com/api/v3/simple/price" +
                "?ids=bitcoin&vs_currencies=usd&include_24hr_change=true" +
                "&include_24hr_high=true&include_24hr_low=true",
        )
        val connection = url.openConnection() as java.net.HttpURLConnection
        try {
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/json")
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val bitcoin = JSONObject(json).getJSONObject("bitcoin")
            MarketData(
                price = bitcoin.getDouble("usd"),
                change = bitcoin.optDouble("usd_24h_change", 1.82),
                high = bitcoin.optDouble("usd_24h_high", 69110.0),
                low = bitcoin.optDouble("usd_24h_low", 66842.0),
            )
        } finally {
            connection.disconnect()
        }
    } catch (error: IOException) {
        Log.i("Hashline", "Market data unavailable; retaining sample values", error)
        null
    } catch (error: JSONException) {
        Log.w("Hashline", "Market data response was invalid; retaining sample values", error)
        null
    }
}

private fun formatUsd(value: Double): String =
    "$" + java.text.DecimalFormat("#,##0.00").format(value)
