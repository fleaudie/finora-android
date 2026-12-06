package com.fleaudie.finora.ui.util

import com.fleaudie.finora.core.model.Money
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

object MoneyFormatter {
    fun format(money: Money): String {
        val currency = Currency.getInstance(money.currencyCode)
        val amount =
            BigDecimal.valueOf(
                money.amountInMinorUnits,
                currency.defaultFractionDigits,
            )

        return NumberFormat
            .getCurrencyInstance()
            .apply {
                this.currency = currency
                minimumFractionDigits = currency.defaultFractionDigits
                maximumFractionDigits = currency.defaultFractionDigits
            }.format(amount)
    }

    fun toInput(money: Money): String {
        val currency = Currency.getInstance(money.currencyCode)

        return BigDecimal
            .valueOf(
                money.amountInMinorUnits,
                currency.defaultFractionDigits,
            ).toPlainString()
    }

    fun parse(
        input: String,
        currencyCode: String,
    ): Money? =
        runCatching {
            val currency = Currency.getInstance(currencyCode)
            val normalized = input.trim().replace(',', '.')

            require(
                normalized.matches(Regex("""-?\d+(\.\d+)?""")),
            )

            val amount =
                BigDecimal(normalized)
                    .movePointRight(currency.defaultFractionDigits)
                    .longValueExact()

            Money(
                amountInMinorUnits = amount,
                currencyCode = currencyCode,
            )
        }.getOrNull()
}
