package com.youssef.ledgerpos.core

import kotlin.math.abs

/**
 * Money is always a whole number of minor units (piastres), never a floating point value.
 * A till that drifts by a piastre per sale is a till the owner stops trusting.
 */
object Money {

    const val EGP = "EGP"

    fun format(minor: Long, currency: String = EGP): String {
        val negative = minor < 0
        val absolute = abs(minor)
        val whole = absolute / 100
        val fraction = absolute % 100
        val grouped = whole.toString()
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
        val symbol = if (currency == EGP) "E£" else "$currency "
        return buildString {
            if (negative) append('-')
            append(symbol)
            append(grouped)
            append('.')
            append(fraction.toString().padStart(2, '0'))
        }
    }

    fun parse(text: String): Long? {
        val cleaned = text.trim().replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return null
        val parts = cleaned.split('.')
        if (parts.size > 2) return null
        val whole = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return null
        val fractionText = if (parts.size == 2) parts[1] else ""
        if (fractionText.length > 2 && fractionText.drop(2).any { it != '0' }) return null
        val fraction = fractionText.take(2).padEnd(2, '0').toLongOrNull() ?: return null
        return whole * 100 + fraction
    }

    /** Egyptian VAT is 14% on most goods; the rate is injected so it can change per shop. */
    fun taxOn(subtotalMinor: Long, ratePercent: Int): Long =
        (subtotalMinor * ratePercent + 50) / 100
}
