package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ksheerasagara.viewmodel.DairyViewModel

@Composable
fun CowsTab(viewModel: DairyViewModel) {
    val cows by viewModel.cows.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Herd", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cows) { cow ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(cow.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(cow.breed ?: "Unknown Breed", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        SuggestionChip(
                            onClick = { },
                            label = { Text(cow.status, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    }
}
