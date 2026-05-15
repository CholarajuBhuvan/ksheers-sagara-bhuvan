package com.example.ksheerasagara.model

import com.google.firebase.Timestamp

data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val baseMilkRate: Double? = null
)

data class MilkSlip(
    val id: String = "",
    val userId: String = "",
    val date: Timestamp = Timestamp.now(),
    val liters: Double = 0.0,
    val fatPercent: Double = 0.0,
    val snfPercent: Double = 0.0,
    val ratePerLiter: Double = 0.0,
    val totalAmount: Double = 0.0,
    val cowId: String? = null
)

data class Expense(
    val id: String = "",
    val userId: String = "",
    val date: Timestamp = Timestamp.now(),
    val category: String = "Other",
    val amount: Double = 0.0,
    val description: String = "",
    val cowId: String? = null
)

data class Cow(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val breed: String? = null,
    val tagNumber: String? = null,
    val status: String = "Milking"
)

data class FinancialStats(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val profitPerLiter: Double = 0.0,
    val expenseByCategory: Map<String, Double> = emptyMap()
)
