package com.example.domain

import java.util.Locale

object Formatters {
    private val viLocale = Locale.forLanguageTag("vi-VN")

    fun formatGpa(value: Double): String = String.format(viLocale, "%.2f", value)

    fun formatScore10(value: Double): String = String.format(viLocale, "%.2f", value)

    fun formatScore10Compact(value: Double): String {
        val rounded = kotlin.math.round(value * 100.0) / 100.0
        return if (rounded % 1.0 == 0.0) {
            String.format(viLocale, "%.1f", rounded)
        } else {
            String.format(viLocale, "%.2f", rounded).trimEnd('0').trimEnd(',')
        }
    }

    fun formatPercent(value: Double): String = String.format(viLocale, "%.1f%%", value)

    fun formatDelta(delta: Double): String {
        val sign = if (delta >= 0.0) "+" else ""
        return "$sign${String.format(viLocale, "%.2f", delta)}"
    }

    fun parseDecimalInput(raw: String): Double? {
        val cleaned = raw.trim().replace(',', '.')
        if (cleaned.isEmpty()) return null
        return cleaned.toDoubleOrNull()
    }
}
