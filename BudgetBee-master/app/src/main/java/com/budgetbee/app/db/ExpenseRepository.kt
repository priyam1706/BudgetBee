package com.budgetbee.app.db

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ExpenseRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun userId(): String = auth.currentUser?.uid ?: ""

    private fun userExpensesCollection() =
        db.collection("users").document(userId()).collection("expenses")

    // Add expense to Firestore
    suspend fun addExpense(expense: FirestoreExpense) {
        val docRef = userExpensesCollection().document()
        val withId = expense.copy(id = docRef.id, userId = userId())
        docRef.set(withId.toMap()).await()
    }

    // Delete expense from Firestore
    suspend fun deleteExpense(expenseId: String) {
        userExpensesCollection().document(expenseId).delete().await()
    }

    // Real-time listener — all expenses ordered by timestamp
    fun getAllExpenses(): Flow<List<FirestoreExpense>> = callbackFlow {
        val listener = userExpensesCollection()
            .orderBy("timeStamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val expenses = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { FirestoreExpense.fromMap(it, doc.id) }
                } ?: emptyList()
                trySend(expenses)
            }
        awaitClose { listener.remove() }
    }

    // Real-time listener — latest 8 expenses
    fun getLatest8Expenses(): Flow<List<FirestoreExpense>> = callbackFlow {
        val listener = userExpensesCollection()
            .orderBy("timeStamp", Query.Direction.DESCENDING)
            .limit(8)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val expenses = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { FirestoreExpense.fromMap(it, doc.id) }
                } ?: emptyList()
                trySend(expenses)
            }
        awaitClose { listener.remove() }
    }
}
