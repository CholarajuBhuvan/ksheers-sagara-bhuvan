package com.example.ksheerasagara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheerasagara.model.*
import com.example.ksheerasagara.service.GeminiService
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.ktx.app
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class DairyViewModel : ViewModel() {
    private val db = Firebase.firestore(Firebase.app, "ai-studio-9a6da6be-5507-4e44-9085-b00ab1403ab7")
    private val auth = Firebase.auth
    private val geminiService = GeminiService()

    private val _slips = MutableStateFlow<List<MilkSlip>>(emptyList())
    val slips: StateFlow<List<MilkSlip>> = _slips

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses

    private val _cows = MutableStateFlow<List<Cow>>(emptyList())
    val cows: StateFlow<List<Cow>> = _cows

    private val _stats = MutableStateFlow(FinancialStats())
    val stats: StateFlow<FinancialStats> = _stats

    private val _advice = MutableStateFlow<List<String>>(emptyList())
    val advice: StateFlow<List<String>> = _advice

    init {
        loadData()
    }

    private fun loadData() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId).collection("milkSlips")
            .addSnapshotListener { snapshot, _ ->
                _slips.value = snapshot?.toObjects(MilkSlip::class.java) ?: emptyList()
                calculateStats()
            }

        db.collection("users").document(userId).collection("expenses")
            .addSnapshotListener { snapshot, _ ->
                _expenses.value = snapshot?.toObjects(Expense::class.java) ?: emptyList()
                calculateStats()
            }

        db.collection("users").document(userId).collection("cows")
            .addSnapshotListener { snapshot, _ ->
                _cows.value = snapshot?.toObjects(Cow::class.java) ?: emptyList()
            }
    }

    private fun calculateStats() {
        val income = _slips.value.sumOf { it.totalAmount }
        val exp = _expenses.value.sumOf { it.amount }
        val liters = _slips.value.sumOf { it.liters }
        val categoryMap = _expenses.value.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        _stats.value = FinancialStats(
            totalIncome = income,
            totalExpenses = exp,
            netProfit = income - exp,
            profitPerLiter = if (liters > 0) (income - exp) / liters else 0.0,
            expenseByCategory = categoryMap
        )

        if (income > 0) {
            fetchAdvice()
        }
    }

    private fun fetchAdvice() {
        viewModelScope.launch {
            _advice.value = geminiService.getDairyAdvice(
                _stats.value.totalIncome,
                _stats.value.totalExpenses,
                _stats.value.expenseByCategory
            )
        }
    }

    fun addMilkSlip(slip: MilkSlip) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val docRef = db.collection("users").document(userId).collection("milkSlips").document()
            docRef.set(slip.copy(id = docRef.id, userId = userId)).await()
        }
    }

    fun addExpense(expense: Expense) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val docRef = db.collection("users").document(userId).collection("expenses").document()
            docRef.set(expense.copy(id = docRef.id, userId = userId)).await()
        }
    }

    fun addCow(cow: Cow) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val docRef = db.collection("users").document(userId).collection("cows").document()
            docRef.set(cow.copy(id = docRef.id, userId = userId)).await()
        }
    }
}
