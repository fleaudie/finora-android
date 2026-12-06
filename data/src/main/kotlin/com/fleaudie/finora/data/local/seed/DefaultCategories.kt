package com.fleaudie.finora.data.local.seed

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType

internal object DefaultCategories {
    fun create(timestamp: Long): List<Category> = incomeCategories(timestamp) + expenseCategories(timestamp)

    private fun incomeCategories(timestamp: Long): List<Category> =
        listOf(
            createCategory(
                "income_salary",
                "Salary",
                CategoryType.INCOME,
                CategoryIcon.SALARY,
                CategoryColor.GREEN,
                timestamp,
            ),
            createCategory(
                "income_freelance",
                "Freelance",
                CategoryType.INCOME,
                CategoryIcon.FREELANCE,
                CategoryColor.BLUE,
                timestamp,
            ),
            createCategory(
                "income_investment",
                "Investment",
                CategoryType.INCOME,
                CategoryIcon.INVESTMENT,
                CategoryColor.PURPLE,
                timestamp,
            ),
            createCategory(
                "income_gift",
                "Gift",
                CategoryType.INCOME,
                CategoryIcon.GIFT,
                CategoryColor.PINK,
                timestamp,
            ),
            createCategory(
                "income_other",
                "Other Income",
                CategoryType.INCOME,
                CategoryIcon.OTHER,
                CategoryColor.GRAY,
                timestamp,
            ),
        )

    private fun expenseCategories(timestamp: Long): List<Category> =
        essentialExpenses(timestamp) + lifestyleExpenses(timestamp)

    private fun essentialExpenses(timestamp: Long): List<Category> =
        listOf(
            createCategory(
                "expense_food",
                "Food & Dining",
                CategoryType.EXPENSE,
                CategoryIcon.FOOD,
                CategoryColor.ORANGE,
                timestamp,
            ),
            createCategory(
                "expense_groceries",
                "Groceries",
                CategoryType.EXPENSE,
                CategoryIcon.GROCERIES,
                CategoryColor.GREEN,
                timestamp,
            ),
            createCategory(
                "expense_transport",
                "Transport",
                CategoryType.EXPENSE,
                CategoryIcon.TRANSPORT,
                CategoryColor.BLUE,
                timestamp,
            ),
            createCategory(
                "expense_housing",
                "Housing",
                CategoryType.EXPENSE,
                CategoryIcon.HOUSING,
                CategoryColor.PURPLE,
                timestamp,
            ),
            createCategory(
                "expense_bills",
                "Bills & Utilities",
                CategoryType.EXPENSE,
                CategoryIcon.BILLS,
                CategoryColor.YELLOW,
                timestamp,
            ),
            createCategory(
                "expense_health",
                "Health",
                CategoryType.EXPENSE,
                CategoryIcon.HEALTH,
                CategoryColor.RED,
                timestamp,
            ),
        )

    private fun lifestyleExpenses(timestamp: Long): List<Category> =
        listOf(
            createCategory(
                "expense_shopping",
                "Shopping",
                CategoryType.EXPENSE,
                CategoryIcon.SHOPPING,
                CategoryColor.PINK,
                timestamp,
            ),
            createCategory(
                "expense_entertainment",
                "Entertainment",
                CategoryType.EXPENSE,
                CategoryIcon.ENTERTAINMENT,
                CategoryColor.PURPLE,
                timestamp,
            ),
            createCategory(
                "expense_education",
                "Education",
                CategoryType.EXPENSE,
                CategoryIcon.EDUCATION,
                CategoryColor.TEAL,
                timestamp,
            ),
            createCategory(
                "expense_travel",
                "Travel",
                CategoryType.EXPENSE,
                CategoryIcon.TRAVEL,
                CategoryColor.BLUE,
                timestamp,
            ),
            createCategory(
                "expense_other",
                "Other Expense",
                CategoryType.EXPENSE,
                CategoryIcon.OTHER,
                CategoryColor.GRAY,
                timestamp,
            ),
        )

    private fun createCategory(
        id: String,
        name: String,
        type: CategoryType,
        icon: CategoryIcon,
        color: CategoryColor,
        timestamp: Long,
    ): Category =
        Category(
            id = id,
            name = name,
            type = type,
            icon = icon,
            color = color,
            createdAt = timestamp,
            updatedAt = timestamp,
            isDefault = true,
        )
}
