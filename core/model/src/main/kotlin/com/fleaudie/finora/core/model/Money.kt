package com.fleaudie.finora.core.model

import java.util.Currency

data class Money(
    val amountInMinorUnits: Long,
    val currencyCode: String,
) {
    init {
        require(currencyCode.matches(CURRENCY_CODE_PATTERN)) {
            "Currency code must contain three uppercase letters."
        }

        val currency = Currency.getInstance(currencyCode)

        require(currency.defaultFractionDigits >= 0) {
            "Currency must support fractional precision."
        }
    }

    private companion object {
        val CURRENCY_CODE_PATTERN = Regex("[A-Z]{3}")
    }
}
