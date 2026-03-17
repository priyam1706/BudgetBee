package com.budgetbee.app.models

import com.budgetbee.app.db.Expense

data class ExpenseGroup(
    val date: String,
    val expenses: List<Expense>
)