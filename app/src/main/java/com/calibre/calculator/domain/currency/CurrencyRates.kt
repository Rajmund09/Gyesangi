package com.calibre.calculator.domain.currency

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val rateFromUsd: BigDecimal
)

object CurrencyRepository {
    // Offline reference rates anchored to 1 USD
    val currencies: List<CurrencyInfo> = listOf(
        CurrencyInfo("USD", "US Dollar", "$", BigDecimal("1.00")),
        CurrencyInfo("INR", "Indian Rupee", "₹", BigDecimal("92.36")),
        CurrencyInfo("EUR", "Euro", "€", BigDecimal("0.92")),
        CurrencyInfo("GBP", "British Pound", "£", BigDecimal("0.79")),
        CurrencyInfo("JPY", "Japanese Yen", "¥", BigDecimal("154.20")),
        CurrencyInfo("CAD", "Canadian Dollar", "C$", BigDecimal("1.39")),
        CurrencyInfo("AUD", "Australian Dollar", "A$", BigDecimal("1.52")),
        CurrencyInfo("AED", "UAE Dirham", "د.إ", BigDecimal("3.67")),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", BigDecimal("1.34")),
        CurrencyInfo("CHF", "Swiss Franc", "Fr", BigDecimal("0.88")),
        CurrencyInfo("CNY", "Chinese Yuan", "¥", BigDecimal("7.24"))
    )

    private val ctx = MathContext(12, RoundingMode.HALF_UP)

    fun convert(amount: BigDecimal, from: CurrencyInfo, to: CurrencyInfo): BigDecimal {
        if (from.code == to.code) return amount
        val inUsd = amount.divide(from.rateFromUsd, ctx)
        return inUsd.multiply(to.rateFromUsd, ctx)
    }

    fun byCode(code: String): CurrencyInfo =
        currencies.firstOrNull { it.code == code } ?: currencies.first()
}
