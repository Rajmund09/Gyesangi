package com.calibre.calculator.domain.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberFormatter {

    private val scientificThresholdHigh = BigDecimal("1E12")
    private val scientificThresholdLow = BigDecimal("1E-9")
    private val sciFormat = DecimalFormat("0.########E0", DecimalFormatSymbols(Locale.US))
    private val groupingSymbols = DecimalFormatSymbols(Locale.US)

    /**
     * Formats a raw user-typed numeric string while preserving in-progress
     * decimals (e.g. "1234." or "1234.00").
     */
    fun formatRawNumber(raw: String): String {
        if (raw.isEmpty()) return "0"
        if (raw == "-") return "−"

        val isNegative = raw.startsWith("-")
        val unsigned = if (isNegative) raw.substring(1) else raw

        if (unsigned.contains("E", ignoreCase = true)) {
            val bd = raw.toBigDecimalOrNull() ?: return raw
            return formatBigDecimal(bd)
        }

        val dotIndex = unsigned.indexOf('.')
        val integerPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        val fractionalPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

        val groupedInt = groupIntegerDigits(integerPart.ifEmpty { "0" })
        val signPrefix = if (isNegative) "−" else ""
        return "$signPrefix$groupedInt$fractionalPart"
    }

    /**
     * Formats a computed [BigDecimal] result cleanly for display.
     */
    fun formatBigDecimal(value: BigDecimal): String {
        val normalized = ExpressionEvaluator.normalizeZero(value)
        if (normalized.compareTo(BigDecimal.ZERO) == 0) return "0"

        val abs = normalized.abs()
        val raw = if (abs >= scientificThresholdHigh || abs < scientificThresholdLow) {
            val rounded = normalized.round(MathContext(10, RoundingMode.HALF_UP))
            sciFormat.format(rounded).replace("-", "−").replace("E−", "e−").replace("E", "e")
        } else {
            val plain = normalized.toPlainString()
            formatRawNumber(plain)
        }
        return raw
    }

    /**
     * Produces a plain decimal string suitable for storing back into a token.
     */
    fun toPlainTokenString(value: BigDecimal): String {
        val normalized = ExpressionEvaluator.normalizeZero(value)
        if (normalized.compareTo(BigDecimal.ZERO) == 0) return "0"
        return normalized.toPlainString()
    }

    private fun groupIntegerDigits(digits: String): String {
        val sb = StringBuilder(digits.length + digits.length / 3)
        var count = 0
        for (i in digits.lastIndex downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append(groupingSymbols.groupingSeparator)
            }
            sb.append(digits[i])
            count++
        }
        return sb.reverse().toString()
    }
}
