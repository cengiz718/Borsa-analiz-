package com.borsaakil.ai

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class MarketQuote(
    val symbol: String,
    val price: Double?,
    val changePercent: Double?,
    val currency: String?,
    val time: String?,
    val error: String? = null
)

object TwelveDataClient {
    private val symbols = listOf(
        "THYAO:XIST", "FROTO:XIST", "TUPRS:XIST", "BIMAS:XIST", "ASELS:XIST",
        "AKBNK:XIST", "SISE:XIST", "TCELL:XIST", "ENKAI:XIST", "PGSUS:XIST",
        "XAU/USD", "XAG/USD", "XPT/USD", "XPD/USD",
        "XBR/USD", "NATURAL_GAS", "HG1", "WHEAT", "CORN", "COFFEE"
    )

    fun fetchAll(apiKey: String): List<MarketQuote> {
        require(apiKey.isNotBlank()) { "Twelve Data API anahtarı girilmedi." }
        val encodedSymbols = URLEncoder.encode(symbols.joinToString(","), "UTF-8")
        val url = URL("https://api.twelvedata.com/quote?symbol=$encodedSymbols")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/json")\n            setRequestProperty("Authorization", "apikey $apiKey")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            if (json.has("status") && json.optString("status") == "error") {
                throw IllegalStateException(json.optString("message", "Veri sağlayıcı hatası"))
            }
            val results = mutableListOf<MarketQuote>()
            for (symbol in symbols) {
                val item = json.optJSONObject(symbol)
                    ?: json.optJSONObject(symbol.substringBefore(":"))
                    ?: if (symbols.size == 1) json else null
                if (item == null) {
                    results += MarketQuote(symbol, null, null, null, null, "Bu sembol için veri dönmedi")
                } else {
                    val rawPrice = item.optString("close").takeIf { it.isNotBlank() && it != "null" }
                        ?: item.optString("price").takeIf { it.isNotBlank() && it != "null" }
                    val price = rawPrice?.toDoubleOrNull()
                    val change = item.optString("percent_change").toDoubleOrNull()
                    results += MarketQuote(
                        symbol = symbol,
                        price = price,
                        changePercent = change,
                        currency = item.optString("currency").takeIf { it.isNotBlank() },
                        time = item.optString("datetime").takeIf { it.isNotBlank() },
                        error = if (price == null) "Fiyat alanı bulunamadı" else null
                    )
                }
            }
            if (code !in 200..299) throw IllegalStateException("Veri servisi HTTP $code: $body")
            return results
        } finally {
            connection.disconnect()
        }
    }
}
