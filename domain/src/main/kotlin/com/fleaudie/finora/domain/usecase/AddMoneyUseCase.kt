package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money

class AddMoneyUseCase {
    operator fun invoke(
        first: Money,
        second: Money,
    ): Money {
        require(first.currencyCode == second.currencyCode) {
            "Cannot add amounts with different currencies."
        }

        return Money(
            amountInMinorUnits =
                Math.addExact(
                    first.amountInMinorUnits,
                    second.amountInMinorUnits,
                ),
            currencyCode = first.currencyCode,
        )
    }
}
