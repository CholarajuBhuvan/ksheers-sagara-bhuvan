package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
fun SlipsTab(viewModel: DairyViewModel) {
    val slips by viewModel.slips.collectAsState()
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Milk Income History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        }
        items(slips) { slip ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sdf.format(slip.date.toDate()), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text("${slip.liters}L @ ₹${slip.ratePerLiter}/L", fontWeight = FontWeight.Bold)
                        Text("Fat: ${slip.fatPercent}% | SNF: ${slip.snfPercent}%", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("₹${slip.totalAmount}", color = Color(0xFF3b82f6), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        if (slips.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                    Text("No milk slips recorded yet.", color = Color.Gray)
                }
            }
        }
    }
}
