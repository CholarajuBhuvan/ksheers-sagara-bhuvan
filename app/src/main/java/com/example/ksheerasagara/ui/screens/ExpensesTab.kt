package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ksheerasagara.viewmodel.DairyViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpensesTab(viewModel: DairyViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Expense History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        }
        items(expenses) { exp ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sdf.format(exp.date.toDate()), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(exp.category, fontWeight = FontWeight.Bold)
                        Text(exp.description, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    Text("₹${exp.amount}", color = Color(0xFFef4444), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
