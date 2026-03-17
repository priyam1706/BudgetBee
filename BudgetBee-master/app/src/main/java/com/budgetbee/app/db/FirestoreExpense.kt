package com.budgetbee.app.db

data class FirestoreExpense(
    val id: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val note: String = "",
    val timeStamp: Long = System.currentTimeMillis(),
    val userId: String = ""
) {
    // Convert to Room Expense for adapters reuse
    fun toExpense(): Expense = Expense(
        id = id.hashCode(),
        amount = amount,
        category = category,
        note = note,
        timeStamp = timeStamp
    )

    // Convert to Map for Firestore
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "amount" to amount,
        "category" to category,
        "note" to note,
        "timeStamp" to timeStamp,
        "userId" to userId
    )

    companion object {
        fun fromMap(map: Map<String, Any>, docId: String): FirestoreExpense {
            return FirestoreExpense(
                id = docId,
                amount = (map["amount"] as? Double) ?: 0.0,
                category = (map["category"] as? String) ?: "",
                note = (map["note"] as? String) ?: "",
                timeStamp = (map["timeStamp"] as? Long) ?: System.currentTimeMillis(),
                userId = (map["userId"] as? String) ?: ""
            )
        }
    }
}
