package com.yariration.presentation.screens.ingredients

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.yariration.data.local.entities.Ingredient
import com.yariration.presentation.viewmodel.IngredientViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientListScreen(
    viewModel: IngredientViewModel,
    onNavigateBack: () -> Unit
) {
    val ingredients by viewModel.ingredients.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedIngredient by viewModel.selectedIngredient.collectAsState()
    val priceHistory by viewModel.priceHistory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showPriceDialog by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("بانک مواد اولیه") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(Icons.Default.FilterList, "فیلتر")
                    }
                    IconButton(onClick = { 
                        viewModel.clearSelection()
                        showAddDialog = true 
                    }) {
                        Icon(Icons.Default.Add, "افزودن")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchIngredients(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("جستجو...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchIngredients("") }) {
                            Icon(Icons.Default.Clear, "پاک کردن")
                        }
                    }
                },
                singleLine = true
            )

            // Error message
            errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            error,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        IconButton(onClick = { viewModel.clearError() }) {
                            Icon(Icons.Default.Close, "بستن")
                        }
                    }
                }
            }

            // Loading indicator
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Ingredient list
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ingredients) { ingredient ->
                        IngredientCard(
                            ingredient = ingredient,
                            onClick = {
                                viewModel.selectIngredient(ingredient)
                                showAddDialog = true
                            },
                            onPriceClick = {
                                viewModel.selectIngredient(ingredient)
                                showPriceDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Dialogs
        if (showAddDialog) {
            IngredientEditDialog(
                ingredient = selectedIngredient,
                onDismiss = {
                    showAddDialog = false
                    viewModel.clearSelection()
                },
                onSave = { ingredient ->
                    viewModel.saveIngredient(ingredient)
                    showAddDialog = false
                },
                onDelete = { ingredient ->
                    viewModel.deleteIngredient(ingredient)
                    showAddDialog = false
                }
            )
        }

        if (showPriceDialog && selectedIngredient != null) {
            PriceHistoryDialog(
                ingredient = selectedIngredient!!,
                priceHistory = priceHistory,
                onDismiss = {
                    showPriceDialog = false
                    viewModel.clearSelection()
                },
                onUpdatePrice = { newPrice ->
                    viewModel.updatePrice(selectedIngredient!!.id, newPrice)
                }
            )
        }

        if (showFilterDialog) {
            FilterDialog(
                onDismiss = { showFilterDialog = false },
                onFilterByCategory = { category ->
                    viewModel.filterByCategory(category)
                    showFilterDialog = false
                },
                onClearFilter = {
                    viewModel.loadIngredients()
                    showFilterDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientCard(
    ingredient: Ingredient,
    onClick: () -> Unit,
    onPriceClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ingredient.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ingredient.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                
                OutlinedButton(
                    onClick = onPriceClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("${ingredient.pricePerKg} تومان")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NutrientChip("پروتئین: ${ingredient.crudeProtein}%")
                NutrientChip("EM: ${ingredient.metabolizableEnergy}")
                NutrientChip("${if (ingredient.basisType == "DM") "خشک" else "خوراک"}")
            }
        }
    }
}

@Composable
fun NutrientChip(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
fun IngredientEditDialog(
    ingredient: Ingredient?,
    onDismiss: () -> Unit,
    onSave: (Ingredient) -> Unit,
    onDelete: (Ingredient) -> Unit
) {
    var name by remember { mutableStateOf(ingredient?.name ?: "") }
    var category by remember { mutableStateOf(ingredient?.category ?: "غلات") }
    var price by remember { mutableStateOf(ingredient?.pricePerKg?.toString() ?: "") }
    var dryMatter by remember { mutableStateOf(ingredient?.dryMatter?.toString() ?: "90") }
    var crudeProtein by remember { mutableStateOf(ingredient?.crudeProtein?.toString() ?: "") }
    var me by remember { mutableStateOf(ingredient?.metabolizableEnergy?.toString() ?: "") }
    var basisType by remember { mutableStateOf(ingredient?.basisType ?: "AF") }
    var suitableFor by remember { mutableStateOf(ingredient?.suitableFor ?: "گاو،گوسفند") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = if (ingredient == null) "افزودن ماده اولیه" else "ویرایش ماده اولیه",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    val categories = listOf("غلات", "سبوس‌ها", "پروتئین‌ها", "مواد معدنی", "افزودنی‌ها", "پری‌میکس")
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("دسته‌بندی") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        category = cat
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("قیمت (تومان/کیلو)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = dryMatter,
                            onValueChange = { dryMatter = it },
                            label = { Text("ماده خشک (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        
                        var basisExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = basisExpanded,
                            onExpandedChange = { basisExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = if (basisType == "DM") "خشک" else "خوراک",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("مبنا") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(basisExpanded) },
                                modifier = Modifier.menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = basisExpanded,
                                onDismissRequest = { basisExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("مبنای ماده خشک") },
                                    onClick = {
                                        basisType = "DM"
                                        basisExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("مبنای خوراک") },
                                    onClick = {
                                        basisType = "AF"
                                        basisExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = crudeProtein,
                        onValueChange = { crudeProtein = it },
                        label = { Text("پروتئین خام (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = me,
                        onValueChange = { me = it },
                        label = { Text("انرژی قابل سوخت‌وساز") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = suitableFor,
                        onValueChange = { suitableFor = it },
                        label = { Text("مناسب برای (با کاما جدا کنید)") },
                        placeholder = { Text("مثال: گاو،گوسفند،مرغ") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (ingredient != null) {
                            OutlinedButton(
                                onClick = { onDelete(ingredient) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Default.Delete, null)
                                Spacer(Modifier.width(4.dp))
                                Text("حذف")
                            }
                        }
                        
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("انصراف")
                        }
                        
                        Button(
                            onClick = {
                                val newIngredient = Ingredient(
                                    id = ingredient?.id ?: 0L,
                                    name = name,
                                    category = category,
                                    dryMatter = dryMatter.toDoubleOrNull() ?: 90.0,
                                    crudeProtein = crudeProtein.toDoubleOrNull() ?: 0.0,
                                    metabolizableEnergy = me.toDoubleOrNull() ?: 0.0,
                                    netEnergy = 0.0,
                                    calcium = 0.0,
                                    phosphorus = 0.0,
                                    ndf = 0.0,
                                    adf = 0.0,
                                    lysine = 0.0,
                                    methionine = 0.0,
                                    pricePerKg = price.toDoubleOrNull() ?: 0.0,
                                    basisType = basisType,
                                    suitableFor = suitableFor,
                                    minPercentage = 0.0,
                                    maxPercentage = 100.0
                                )
                                onSave(newIngredient)
                            },
                            modifier = Modifier.weight(1f),
                            enabled = name.isNotBlank() && price.toDoubleOrNull() != null
                        ) {
                            Text("ذخیره")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriceHistoryDialog(
    ingredient: Ingredient,
    priceHistory: List<com.yariration.data.local.entities.PriceHistory>,
    onDismiss: () -> Unit,
    onUpdatePrice: (Double) -> Unit
) {
    var newPrice by remember { mutableStateOf(ingredient.pricePerKg.toString()) }
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd", Locale("fa")) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "تاریخچه قیمت: ${ingredient.name}",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text("قیمت جدید") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            newPrice.toDoubleOrNull()?.let { onUpdatePrice(it) }
                        },
                        enabled = newPrice.toDoubleOrNull() != null
                    ) {
                        Text("بروز")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "سوابق قیمت:",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(priceHistory) { history ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = dateFormat.format(history.date),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "${history.price} تومان",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HorizontalDivider()
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("بستن")
                }
            }
        }
    }
}

@Composable
fun FilterDialog(
    onDismiss: () -> Unit,
    onFilterByCategory: (String) -> Unit,
    onClearFilter: () -> Unit
) {
    val categories = listOf("غلات", "سبوس‌ها", "پروتئین‌ها", "مواد معدنی", "افزودنی‌ها", "پری‌میکس")

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "فیلتر بر اساس دسته‌بندی",
                    style = MaterialTheme.typography.titleMedium
                )

                categories.forEach { category ->
                    OutlinedButton(
                        onClick = { onFilterByCategory(category) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(category)
                    }
                }

                HorizontalDivider()

                Button(
                    onClick = onClearFilter,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("نمایش همه")
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("بستن")
                }
            }
        }
    }
}
