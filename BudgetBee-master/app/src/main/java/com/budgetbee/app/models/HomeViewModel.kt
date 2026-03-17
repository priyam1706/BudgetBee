package com.budgetbee.app.models

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.budgetbee.app.db.ExpenseRepository
import com.budgetbee.app.db.FirestoreExpense
import com.budgetbee.app.db.Expense
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExpenseRepository()

    private val _latestExpenses = MutableLiveData<List<Expense>>()
    val latestExpenses: LiveData<List<Expense>> = _latestExpenses

    private val _allExpenses = MutableLiveData<List<Expense>>()
    val allExpenses: LiveData<List<Expense>> = _allExpenses

    private val _todayAmount = MutableLiveData<Double>(0.0)
    val todayAmount: LiveData<Double> = _todayAmount

    private val _weekAmount = MutableLiveData<Double>(0.0)
    val weekAmount: LiveData<Double> = _weekAmount

    private val _monthAmount = MutableLiveData<Double>(0.0)
    val monthAmount: LiveData<Double> = _monthAmount

    // Keep raw Firestore expenses for delete
    private var firestoreExpenses = listOf<FirestoreExpense>()

    init {
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            repository.getAllExpenses().collect { expenses ->
                firestoreExpenses = expenses

                // Convert to Room Expense for adapters
                val converted = expenses.map { it.toExpense() }
                _allExpenses.value = converted
                _latestExpenses.value = converted.take(8)

                // Calculate totals
                val now = System.currentTimeMillis()
                _todayAmount.value = expenses
                    .filter { it.timeStamp >= getStartOfDay(now) }
                    .sumOf { it.amount }
                _weekAmount.value = expenses
                    .filter { it.timeStamp >= getStartOfWeek(now) }
                    .sumOf { it.amount }
                _monthAmount.value = expenses
                    .filter { it.timeStamp >= getStartOfMonth(now) }
                    .sumOf { it.amount }
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        // Find matching Firestore expense by timestamp
        val firestoreExpense = firestoreExpenses.find {
            it.timeStamp == expense.timeStamp && it.amount == expense.amount
        }
        firestoreExpense?.let {
            viewModelScope.launch {
                repository.deleteExpense(it.id)
            }
        }
    }

    private fun getStartOfDay(now: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun getStartOfWeek(now: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun getStartOfMonth(now: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
