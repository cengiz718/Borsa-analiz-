package com.borsaakil.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val bg = Color(0xFF08111F)
private val panel = Color(0xFF142238)
private val gold = Color(0xFFE6B85C)
private val muted = Color(0xFF9EADC1)

private data class Asset(val ticker: String, val title: String, val group: String, val drivers: String, val providerSymbol: String)
private val metals = listOf(
    Asset("XAU", "Altın spot", "Kıymetli maden", "Reel faiz • ABD doları • merkez bankası alımları", "XAU/USD"),
    Asset("XAG", "Gümüş spot", "Kıymetli maden", "Sanayi talebi • güneş paneli • altın/gümüş rasyosu", "XAG/USD"),
    Asset("XPT", "Platin spot", "Kıymetli maden", "Otomotiv katalizörleri • arz dengesi", "XPT/USD"),
    Asset("XPD", "Paladyum spot", "Kıymetli maden", "Otomotiv talebi • arz yoğunlaşması", "XPD/USD")
)
private val commodities = listOf(
    Asset("XBR", "Brent petrol", "Enerji", "OPEC+ • stoklar • küresel talep", "XBR/USD"),
    Asset("NG", "Doğal gaz", "Enerji", "Hava durumu • depolama • LNG arzı", "NATURAL_GAS"),
    Asset("HG1", "Bakır", "Sanayi metalleri", "Çin talebi • enerji dönüşümü • maden arzı", "HG1"),
    Asset("WHEAT", "Buğday", "Tarım", "Rekolte • hava koşulları • ihracat kısıtları", "WHEAT"),
    Asset("CORN", "Mısır", "Tarım", "Hasat • yem talebi • biyoyakıt", "CORN"),
    Asset("COFFEE", "Kahve", "Tarım", "Brezilya/Vietnam üretimi • hava koşulları", "COFFEE")
)
private val shares = listOf("THYAO", "FROTO", "TUPRS", "BIMAS", "ASELS", "AKBNK", "SISE", "TCELL", "ENKAI", "PGSUS")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BorsaApp() }
    }
}

@Composable private fun BorsaApp() {
    var page by remember { mutableIntStateOf(0) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("market_data", 0) }
    var apiKey by remember { mutableStateOf(prefs.getString("twelve_data_key", "") ?: "") }
    var quotes by remember { mutableStateOf<Map<String, MarketQuote>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var updatedAt by remember { mutableStateOf("") }

    fun refreshData() {
        if (apiKey.isBlank()) {
            error = "Önce Twelve Data API anahtarınızı girip kaydedin."
            page = 0
            return
        }
        if (loading) return
        loading = true
        error = ""
        Thread {
            try {
                val result = TwelveDataClient.fetchAll(apiKey.trim())
                (context as? ComponentActivity)?.runOnUiThread {
                    quotes = result.associateBy { it.symbol }
                    updatedAt = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale("tr", "TR")).format(java.util.Date())
                    val missing = result.count { it.price == null }
                    error = if (missing > 0) "$missing sembol için veri alınamadı. Sembol veya paket kapsamını kontrol edin." else ""
                    loading = false
                }
            } catch (t: Throwable) {
                (context as? ComponentActivity)?.runOnUiThread {
                    error = t.message ?: "Veri alınırken bilinmeyen hata oluştu."
                    loading = false
                }
            }
        }.start()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = gold, background = bg, surface = panel)) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = panel) {
                    val labels = listOf("Genel", "Hisseler", "Metaller", "Emtialar", "Portföy")
                    val icons = listOf(Icons.Default.Dashboard, Icons.Default.Leaderboard, Icons.Default.Diamond, Icons.Default.Public, Icons.Default.AccountBalanceWallet)
                    labels.forEachIndexed { i, label ->
                        NavigationBarItem(
                            selected = page == i, onClick = { page = i },
                            icon = { Icon(icons[i], contentDescription = label) }, label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = gold, selectedTextColor = gold, indicatorColor = Color(0xFF263B56), unselectedTextColor = muted)
                        )
                    }
                }
            }
        ) { pad ->
            when (page) {
                0 -> Overview(Modifier.padding(pad), apiKey, { apiKey = it; prefs.edit().putString("twelve_data_key", it.trim()).apply() }, quotes, loading, error, updatedAt, ::refreshData)
                1 -> ShareScreen(Modifier.padding(pad), quotes, updatedAt, error)
                2 -> AssetScreen(Modifier.padding(pad), "KIYMETLİ MADENLER", metals, quotes, updatedAt, error)
                3 -> AssetScreen(Modifier.padding(pad), "DİĞER EMTİALAR", commodities, quotes, updatedAt, error)
                else -> Portfolio(Modifier.padding(pad))
            }
        }
    }
}

@Composable private fun Screen(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { Column(verticalArrangement = Arrangement.spacedBy(13.dp), content = content) }
    }
}

@Composable private fun Brand() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text("BORSA AKIL AI", color = gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Çoklu varlık araştırma terminali", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        Surface(color = Color(0xFF293B52), shape = RoundedCornerShape(50)) {
            Text("VERİLİ", color = gold, fontSize = 10.sp, modifier = Modifier.padding(10.dp))
        }
    }
}

@Composable private fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}

private fun quoteFor(quotes: Map<String, MarketQuote>, symbol: String): MarketQuote? =
    quotes[symbol] ?: quotes[symbol.substringBefore(":")]

private fun priceText(q: MarketQuote?): String = q?.price?.let {
    NumberFormat.getNumberInstance(Locale("tr", "TR")).format(it)
} ?: "—"

@Composable private fun QuoteLine(label: String, q: MarketQuote?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(q?.time ?: if (q?.error != null) q.error else "Veri bekleniyor", color = muted, fontSize = 10.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(priceText(q), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            q?.changePercent?.let { Text("%" + String.format(Locale("tr", "TR"), "%.2f", it), color = if (it >= 0) Color(0xFF65D6A0) else Color(0xFFFF7777), fontSize = 11.sp) }
        }
    }
}

@Composable private fun Overview(
    modifier: Modifier, apiKey: String, onApiKey: (String) -> Unit,
    quotes: Map<String, MarketQuote>, loading: Boolean, error: String, updatedAt: String, onRefresh: () -> Unit
) = Screen(modifier) {
    Brand()
    CardBox {
        Text("GERÇEK VERİ BAĞLANTISI", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Twelve Data API anahtarı", color = Color.White, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = apiKey, onValueChange = onApiKey, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("API anahtarınızı buraya yapıştırın") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true, colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = gold, unfocusedBorderColor = muted,
                focusedLabelColor = gold, cursorColor = gold
            )
        )
        Text("Anahtar yalnızca bu cihazın uygulama ayarlarında saklanır. GitHub deposuna yazılmaz.", color = muted, fontSize = 10.sp)
        Button(onClick = { onApiKey(apiKey) ; onRefresh() }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(17.dp), strokeWidth = 2.dp)
            else Icon(Icons.Default.Sync, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (loading) "Veriler alınıyor..." else "Kaydet ve piyasayı güncelle")
        }
        Text("API anahtarı: twelvedata.com adresinden alınır.", color = muted, fontSize = 10.sp)
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF9B82), fontSize = 12.sp)
        if (updatedAt.isNotBlank()) Text("Son başarılı sorgu: $updatedAt", color = Color(0xFF65D6A0), fontSize = 11.sp)
    }
    CardBox {
        Text("PİYASA ÖZETİ", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        QuoteLine("THYAO • BIST", quoteFor(quotes, "THYAO:XIST"))
        HorizontalDivider(color = Color(0xFF34445A))
        QuoteLine("Altın • XAU/USD", quoteFor(quotes, "XAU/USD"))
        HorizontalDivider(color = Color(0xFF34445A))
        QuoteLine("Gümüş • XAG/USD", quoteFor(quotes, "XAG/USD"))
    }
    Text("Varlık evreni", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    CardBox {
        Text("10 hisse • 4 kıymetli maden • 6 emtia", color = gold, fontWeight = FontWeight.Bold)
        Text("Fiyatlar veri sağlayıcısından gelir. Gecikme, sembol kapsamı ve kullanım kotası sağlayıcı planına bağlıdır.", color = muted, fontSize = 12.sp)
    }
}

@Composable private fun ShareScreen(modifier: Modifier, quotes: Map<String, MarketQuote>, updatedAt: String, error: String) = Screen(modifier) {
    Brand()
    Text("BIST HİSSELERİ", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Text(if (updatedAt.isBlank()) "Genel sekmesinden API anahtarınızı girip güncelleyin." else "Son sorgu: $updatedAt", color = muted, fontSize = 11.sp)
    if (error.isNotBlank()) Text(error, color = Color(0xFFFF9B82), fontSize = 11.sp)
    shares.forEach { s ->
        CardBox { QuoteLine(s, quoteFor(quotes, "$s:XIST")) }
    }
}

@Composable private fun AssetScreen(modifier: Modifier, title: String, data: List<Asset>, quotes: Map<String, MarketQuote>, updatedAt: String, error: String) = Screen(modifier) {
    Brand()
    Text(title, color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Text(if (updatedAt.isBlank()) "Genel sekmesinden API anahtarınızı girip güncelleyin." else "Son sorgu: $updatedAt", color = muted, fontSize = 11.sp)
    if (error.isNotBlank()) Text(error, color = Color(0xFFFF9B82), fontSize = 11.sp)
    data.forEach { a ->
        CardBox {
            QuoteLine(a.title, quoteFor(quotes, a.providerSymbol))
            Text(a.ticker + " • " + a.group, color = gold, fontSize = 10.sp)
            HorizontalDivider(color = Color(0xFF34445A))
            Text("Temel fiyat sürücüleri", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(a.drivers, color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable private fun Portfolio(modifier: Modifier) = Screen(modifier) {
    Brand()
    CardBox {
        Text("SANAL PORTFÖY", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Henüz portföy kaydı yok", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Canlı fiyatlar bağlandıktan sonra sanal alım-satım ve performans takibi eklenecek. Bu ekranda örnek bakiye gösterilmez.", color = muted, fontSize = 12.sp)
    }
    Text("Uygulama emir iletmez ve gerçek para işlemi yapmaz.", color = muted, fontSize = 12.sp)
}
