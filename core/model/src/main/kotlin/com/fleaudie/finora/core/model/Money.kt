package com.fleaudie.finora.core.model

data class Money(
    val amountInMinorUnits: Long,
    val currencyCode: String,
) {
    init {
        require(currencyCode.matches(Regex("[A-Z]{3}"))) {
            "Currency code must contain three uppercase letters."
        }
    }
}
