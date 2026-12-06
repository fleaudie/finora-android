package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CategoryType

internal val CategoryType.labelRes: Int
    get() =
        when (this) {
            CategoryType.INCOME -> R.string.category_income
            CategoryType.EXPENSE -> R.string.category_expense
        }
