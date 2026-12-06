package com.fleaudie.finora.feature.categories

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CategoryIcon

internal val CategoryIcon.imageVector: ImageVector
    get() =
        when (this) {
            CategoryIcon.SALARY -> Icons.Default.AccountBalanceWallet
            CategoryIcon.FREELANCE -> Icons.Default.Work
            CategoryIcon.INVESTMENT -> Icons.Default.TrendingUp
            CategoryIcon.GIFT -> Icons.Default.CardGiftcard
            CategoryIcon.FOOD -> Icons.Default.Restaurant
            CategoryIcon.GROCERIES -> Icons.Default.ShoppingCart
            CategoryIcon.TRANSPORT -> Icons.Default.DirectionsCar
            CategoryIcon.HOUSING -> Icons.Default.Home
            CategoryIcon.BILLS -> Icons.Default.ReceiptLong
            CategoryIcon.SHOPPING -> Icons.Default.ShoppingBag
            CategoryIcon.HEALTH -> Icons.Default.Favorite
            CategoryIcon.ENTERTAINMENT -> Icons.Default.SportsEsports
            CategoryIcon.EDUCATION -> Icons.Default.School
            CategoryIcon.TRAVEL -> Icons.Default.Flight
            CategoryIcon.PETS -> Icons.Default.Pets
            CategoryIcon.FITNESS -> Icons.Default.FitnessCenter
            CategoryIcon.SUBSCRIPTION -> Icons.Default.Subscriptions
            CategoryIcon.OTHER -> Icons.Default.MoreHoriz
        }

internal val CategoryIcon.labelRes: Int
    get() =
        when (this) {
            CategoryIcon.SALARY -> R.string.category_icon_salary
            CategoryIcon.FREELANCE -> R.string.category_icon_freelance
            CategoryIcon.INVESTMENT -> R.string.category_icon_investment
            CategoryIcon.GIFT -> R.string.category_icon_gift
            CategoryIcon.FOOD -> R.string.category_icon_food
            CategoryIcon.GROCERIES -> R.string.category_icon_groceries
            CategoryIcon.TRANSPORT -> R.string.category_icon_transport
            CategoryIcon.HOUSING -> R.string.category_icon_housing
            CategoryIcon.BILLS -> R.string.category_icon_bills
            CategoryIcon.SHOPPING -> R.string.category_icon_shopping
            CategoryIcon.HEALTH -> R.string.category_icon_health
            CategoryIcon.ENTERTAINMENT -> R.string.category_icon_entertainment
            CategoryIcon.EDUCATION -> R.string.category_icon_education
            CategoryIcon.TRAVEL -> R.string.category_icon_travel
            CategoryIcon.PETS -> R.string.category_icon_pets
            CategoryIcon.FITNESS -> R.string.category_icon_fitness
            CategoryIcon.SUBSCRIPTION -> R.string.category_icon_subscription
            CategoryIcon.OTHER -> R.string.category_icon_other
        }
