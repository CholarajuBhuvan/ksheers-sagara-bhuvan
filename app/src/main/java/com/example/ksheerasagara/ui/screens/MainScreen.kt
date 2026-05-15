package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ksheerasagara.model.Cow
import com.example.ksheerasagara.model.Expense
import com.example.ksheerasagara.model.MilkSlip
import com.example.ksheerasagara.viewmodel.DairyViewModel
import com.google.firebase.Timestamp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: DairyViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSlip by remember { mutableStateOf(false) }
    var showAddExpense by remember { mutableStateOf(false) }
    var showAddCow by remember { mutableStateOf(false) }

    val stats by viewModel.stats.collectAsState()
    val advice by viewModel.advice.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ksheera-Sagara", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Handle Logout */ }) {
                        Icon(Icons.Default.ExitToApp, "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, "Dashboard") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.List, "Slips") },
                    label = { Text("Income") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.ShoppingCart, "Expenses") },
                    label = { Text("Expense") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, "Cows") },
                    label = { Text("Cows") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        1 -> showAddSlip = true
                        2 -> showAddExpense = true
                        3 -> showAddCow = true
                        else -> showAddSlip = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> DashboardTab(stats, advice)
                1 -> SlipsTab(viewModel)
                2 -> ExpensesTab(viewModel)
                3 -> CowsTab(viewModel)
            }
        }
    }

    if (showAddSlip) AddSlipDialog(onDismiss = { showAddSlip = false }, onConfirm = { viewModel.addMilkSlip(it) })
    if (showAddExpense) AddExpenseDialog(onDismiss = { showAddExpense = false }, onConfirm = { viewModel.addExpense(it) })
    if (showAddCow) AddCowDialog(onDismiss = { showAddCow = false }, onConfirm = { viewModel.addCow(it) })
}

@Composable
fun DashboardTab(stats: com.example.ksheerasagara.model.FinancialStats, advice: List<String>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StatCard(
                title = "Net Profit",
                value = "₹${stats.netProfit}",
                subValue = "Profit per Liter: ₹${String.format("%.2f", stats.profitPerLiter)}",
                color = if (stats.netProfit >= 0) Color(0xFF10b981) else Color(0xFFef4444)
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    StatCard("Income", "₹${stats.totalIncome}", "Total Sales", Color(0xFF3b82f6))
                }
                Box(modifier = Modifier.weight(1f)) {
                    StatCard("Expenses", "₹${stats.totalExpenses}", "Total Input", Color(0xFFf59e0b))
                }
            }
        }
        item {
            Text("AI Farm Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(advice) { tip ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(tip, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun Arrangement.spacedGuide(size: androidx.compose.ui.unit.Dp) = Arrangement.spacedBy(size)

@Composable
fun StatCard(title: String, value: String, subValue: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Text(value, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = color)
            Text(subValue, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
        }
    }
}

@Composable
fun AddSlipDialog(onDismiss: () -> Unit, onConfirm: (MilkSlip) -> Unit) {
    var liters by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Milk Slip") },
        text = {
            Column {
                OutlinedTextField(value = liters, onValueChange = { liters = it }, label = { Text("Liters") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = rate, onValueChange = { rate = it }, label = { Text("Rate per Liter") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = {
            Button(onClick = {
                val l = liters.toDoubleOrNull() ?: 0.0
                val r = rate.toDoubleOrNull() ?: 0.0
                onConfirm(MilkSlip(liters = l, fatPercent = fat.toDoubleOrNull() ?: 0.0, ratePerLiter = r, totalAmount = l * r))
                onDismiss()
            }) { Text("Save") }
        }
    )
}

@Composable
fun AddExpenseDialog(onDismiss: () -> Unit, onConfirm: (Expense) -> Unit) {
    var category by remember { mutableStateOf("Fodder") }
    var amount by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Expense") },
        text = {
            Column {
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(Expense(category = category, amount = amount.toDoubleOrNull() ?: 0.0, description = desc))
                onDismiss()
            }) { Text("Save") }
        }
    )
}

@Composable
fun AddCowDialog(onDismiss: () -> Unit, onConfirm: (Cow) -> Unit) {
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Cow") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = breed, onValueChange = { breed = it }, label = { Text("Breed") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(Cow(name = name, breed = breed))
                onDismiss()
            }) { Text("Register") }
        }
    )
}
