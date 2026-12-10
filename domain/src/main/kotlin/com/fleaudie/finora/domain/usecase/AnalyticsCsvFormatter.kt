package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import java.math.BigDecimal
import java.util.Currency

internal object AnalyticsCsvFormatter {
    fun formatMoney(money: Money?): String =
        money
            ?.let { amount ->
                currencyFractionDigits(amount.currencyCode)
                    ?.let { fractionDigits ->
                        BigDecimal
                            .valueOf(
                                amount.amountInMinorUnits,
                                fractionDigits,
                            ).toPlainString()
                    }
            }.orEmpty()

    fun formatDecimal(value: BigDecimal?): String = value?.toPlainString().orEmpty()

    fun sanitizeText(value: String): String {
        val firstCharacter =
            value.trimStart().firstOrNull()

        val isPotentialFormula =
            firstCharacter in FORMULA_PREFIXES ||
                value.startsWith('\t') ||
                value.startsWith('\r') ||
                value.startsWith('\n')

        return if (isPotentialFormula) {
            "'$value"
        } else {
            value
        }
    }

    fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")

        return "\"$escaped\""
    }

    private fun currencyFractionDigits(currencyCode: String): Int? =
        runCatching {
            Currency
                .getInstance(currencyCode)
                .defaultFractionDigits
        }.getOrNull()
            ?.takeIf { it >= 0 }

    private val FORMULA_PREFIXES =
        setOf('=', '+', '-', '@', '＝', '＋', '－', '＠')
}
