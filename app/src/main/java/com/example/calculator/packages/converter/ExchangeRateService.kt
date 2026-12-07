package com.example.calculator.packages.converter

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExchangeRateSnapshot(
    /** Map of currency code (e.g. "EUR") to amount per 1 USD (e.g. 0.92). */
    val usdToCurrencyRates: Map<String, Double>,
    val updatedLabel: String
)

object ExchangeRateService {

    private val endpoints = listOf(
        "https://api.frankfurter.app/latest?from=USD",
        "https://open.er-api.com/v6/latest/USD"
    )

    private val ratesBlockRegex = Regex(""""rates"\s*:\s*\{([^}]*)\}""")
    private val rateEntryRegex = Regex(""""([A-Z]{3})"\s*:\s*(-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)""")
    private val dateRegex = Regex(""""date"\s*:\s*"([^"]+)"""")

    suspend fun fetchLatestRates(): Result<ExchangeRateSnapshot> = withContext(Dispatchers.IO) {
        var lastError: Throwable? = null
        for (endpoint in endpoints) {
            val attempt = runCatching {
                val json = httpGet(endpoint)
                parseRatesJson(json).getOrThrow()
            }
            if (attempt.isSuccess) {
                return@withContext attempt
            }
            lastError = attempt.exceptionOrNull()
        }
        Result.failure(lastError ?: IllegalStateException("Unable to sync exchange rates"))
    }

    /**
     * Pure Kotlin parser for Frankfurter / Open ER-API JSON responses.
     * Returns a map of currency codes to units per 1 USD (always including USD = 1.0).
     */
    fun parseRatesJson(json: String): Result<ExchangeRateSnapshot> {
        val ratesMatch = ratesBlockRegex.find(json)
            ?: return Result.failure(IllegalArgumentException("Rates payload missing"))

        val ratesBody = ratesMatch.groupValues[1]
        val parsed = mutableMapOf("USD" to 1.0)
        rateEntryRegex.findAll(ratesBody).forEach { match ->
            val code = match.groupValues[1]
            val value = match.groupValues[2].toDoubleOrNull()
            if (value != null && value > 0.0) {
                parsed[code] = value
            }
        }

        if (parsed.size <= 1) {
            return Result.failure(IllegalArgumentException("No valid currency rates found"))
        }

        val dateLabel = dateRegex.find(json)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
            ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

        return Result.success(
            ExchangeRateSnapshot(
                usdToCurrencyRates = parsed,
                updatedLabel = dateLabel
            )
        )
    }

    private fun httpGet(urlStr: String): String {
        val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                reader.readText()
            }
        } finally {
            connection.disconnect()
        }
    }
}

class ExchangeRateStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ExchangeRateSnapshot? {
        val rawRates = prefs.getString(KEY_RATES, null).orEmpty()
        val updatedLabel = prefs.getString(KEY_UPDATED_LABEL, null).orEmpty()
        if (rawRates.isBlank() || updatedLabel.isBlank()) return null

        val map = mutableMapOf("USD" to 1.0)
        rawRates.split(";").forEach { item ->
            val parts = item.split("=")
            if (parts.size == 2) {
                val value = parts[1].toDoubleOrNull()
                if (value != null && value > 0.0) {
                    map[parts[0]] = value
                }
            }
        }
        return if (map.size > 1) ExchangeRateSnapshot(map, updatedLabel) else null
    }

    fun save(snapshot: ExchangeRateSnapshot) {
        val encoded = snapshot.usdToCurrencyRates.entries.joinToString(";") { (k, v) -> "$k=$v" }
        prefs.edit()
            .putString(KEY_RATES, encoded)
            .putString(KEY_UPDATED_LABEL, snapshot.updatedLabel)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "calculator_exchange_rates"
        private const val KEY_RATES = "usd_rates"
        private const val KEY_UPDATED_LABEL = "updated_label"
    }
}
