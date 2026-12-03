package com.yariration.presentation.screens.formulation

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yariration.data.local.entities.AnimalInfo
import com.yariration.presentation.viewmodel.FormulationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulationScreen(
    viewModel: FormulationViewModel,
    onNavigateBack: () -> Unit
) {
    val animalInfoList by viewModel.animalInfoList.collectAsState()
    val selectedAnimalInfo by viewModel.selectedAnimalInfo.collectAsState()
    val availableIngredients by viewModel.availableIngredients.collectAsState()
    val selectedIngredients by viewModel.selectedIngredients.collectAsState()
    val formulationResult by viewModel.formulationResult.collectAsState()
    val isFormulating by viewModel.isFormulating.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val rationName by viewModel.rationName.collectAsState()
    val isManualMode by viewModel.isManualMode.collectAsState()

    var showAnimalSelectDialog by remember { mutableStateOf(false) }
    var showIngredientSelectDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("فرمولاسیون جیره") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    if (formulationResult != null) {
                        IconButton(onClick = { viewModel.clearFormulation() }) {
                            Icon(Icons.Default.Refresh, "شروع مجدد")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error message
            if (errorMessage != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                errorMessage!!,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            IconButton(onClick = { viewModel.clearError() }) {
                                Icon(Icons.Default.Close, "بستن")
                            }
                        }
                    }
                }
            }

            // Step 1: Select Animal
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Pets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "۱. انتخاب دام",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        if (selectedAnimalInfo != null) {
                            AnimalInfoSummary(selectedAnimalInfo!!)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showAnimalSelectDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Edit, null)
                                Spacer(Modifier.width(4.dp))
                                Text("تغییر دام")
                            }
                        } else {
                            Button(
                                onClick = { showAnimalSelectDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(4.dp))
                                Text("انتخاب دام")
                            }
                        }
                    }
                }
            }

            // Step 2: Choose Formulation Mode
            if (selectedAnimalInfo != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "۲. روش فرمولاسیون",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !isManualMode,
                                    onClick = { viewModel.setManualMode(false) },
                                    label = { Text("خودکار (LP)") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            null,
                                            Modifier.size(18.dp)
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = isManualMode,
                                    onClick = { viewModel.setManualMode(true) },
                                    label = { Text("دستی") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.TouchApp,
                                            null,
                                            Modifier.size(18.dp)
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Step 3: Manual ingredient selection or Auto formulation
            if (selectedAnimalInfo != null && formulationResult == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.List,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (isManualMode) "۳. انتخاب مواد اولیه" else "۳. فرمولاسیون",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            if (isManualMode) {
                                // Manual mode
                                Text(
                                    "مواد اولیه در دسترس: ${availableIngredients.size} مورد",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                if (selectedIngredients.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    val total = selectedIngredients.values.sum()
                                    Text(
                                        "مجموع: ${"%.1f".format(total)}%",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (total >= 99.0 && total <= 101.0)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.error
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = { showIngredientSelectDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Add, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("انتخاب مواد اولیه")
                                }

                                if (selectedIngredients.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Button(
                                        onClick = { viewModel.analyzeManualFormulation() },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !isFormulating
                                    ) {
                                        if (isFormulating) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        } else {
                                            Icon(Icons.Default.Calculate, null)
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Text("تحلیل جیره")
                                    }
                                }
                            } else {
                                // Automatic mode
                                Text(
                                    "فرمولاسیون خودکار با بهینه‌سازی Linear Programming",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "• کمترین هزینه\n• رعایت نیازهای غذایی\n• رعایت محدودیت‌های ایمنی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = { viewModel.formulateAutomatic() },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isFormulating
                                ) {
                                    if (isFormulating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("در حال محاسبه...")
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("فرمولاسیون خودکار")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Results
            if (formulationResult != null) {
                item {
                    FormulationResultCard(
                        result = formulationResult!!,
                        rationName = rationName,
                        onRationNameChange = { viewModel.setRationName(it) },
                        onSave = { viewModel.saveRation() }
                    )
                }
            }
        }

        // Dialogs
        if (showAnimalSelectDialog) {
            AnimalSelectDialog(
                animals = animalInfoList,
                onDismiss = { showAnimalSelectDialog = false },
                onSelect = { animal ->
                    viewModel.selectAnimalInfo(animal)
                    showAnimalSelectDialog = false
                }
            )
        }

        if (showIngredientSelectDialog) {
            ManualIngredientSelectDialog(
                ingredients = availableIngredients,
                selectedIngredients = selectedIngredients,
                onDismiss = { showIngredientSelectDialog = false },
                onToggleIngredient = { id, percentage ->
                    viewModel.toggleIngredient(id, percentage)
                }
            )
        }
    }
}

@Composable
fun AnimalInfoSummary(animalInfo: AnimalInfo) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = animalInfo.name,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${animalInfo.animalType} • ${animalInfo.weight} کیلوگرم",
                style = MaterialTheme.typography.bodyMedium
            )
            if (animalInfo.productionLevel > 0) {
                Text(
                    text = "سطح تولید: ${animalInfo.productionLevel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun AnimalSelectDialog(
    animals: List<AnimalInfo>,
    onDismiss: () -> Unit,
    onSelect: (AnimalInfo) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب دام") },
        text = {
            LazyColumn {
                items(animals) { animal ->
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        onClick = { onSelect(animal) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = animal.name,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${animal.animalType} • ${animal.weight} کیلوگرم",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن")
            }
        }
    )
}

@Composable
fun ManualIngredientSelectDialog(
    ingredients: List<com.yariration.data.local.entities.Ingredient>,
    selectedIngredients: Map<Long, Double>,
    onDismiss: () -> Unit,
    onToggleIngredient: (Long, Double) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب مواد اولیه") },
        text = {
            LazyColumn {
                items(ingredients) { ingredient ->
                    var percentage by remember {
                        mutableStateOf(selectedIngredients[ingredient.id]?.toString() ?: "")
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = ingredient.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = percentage,
                            onValueChange = {
                                percentage = it
                                val value = it.toDoubleOrNull() ?: 0.0
                                onToggleIngredient(ingredient.id, value)
                            },
                            modifier = Modifier.width(80.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            suffix = { Text("%") },
                            singleLine = true
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("تایید")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

@Composable
fun FormulationResultCard(
    result: com.yariration.domain.model.RationFormulationResult,
    rationName: String,
    onRationNameChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "نتیجه فرمولاسیون",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(Modifier.height(16.dp))

            // Cost summary
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("هزینه کل (۱۰۰ کیلو):")
                        Text(
                            "${"%.0f".format(result.totalCostPer100Kg)} تومان",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "روش: ${result.formulationMethod}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Ingredients
            Text("ترکیب جیره:", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            result.formulatedIngredients.forEach { formulated ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        formulated.ingredient.name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${"%.2f".format(formulated.percentage)}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Warnings
            if (result.safetyWarnings.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            "هشدارها:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        result.safetyWarnings.forEach { warning ->
                            Text(
                                "• $warning",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Nutritional summary
            Spacer(Modifier.height(12.dp))
            Text("تحلیل تغذیه‌ای:", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            NutrientRow("پروتئین خام", result.nutritionalAnalysis.actualCP, result.nutritionalAnalysis.requiredCP)
            NutrientRow("انرژی ME", result.nutritionalAnalysis.actualME, result.nutritionalAnalysis.requiredME)
            NutrientRow("کلسیم", result.nutritionalAnalysis.actualCalcium, result.nutritionalAnalysis.requiredCalcium)
            NutrientRow("فسفر", result.nutritionalAnalysis.actualPhosphorus, result.nutritionalAnalysis.requiredPhosphorus)

            // Save section
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = rationName,
                onValueChange = onRationNameChange,
                label = { Text("نام جیره") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("مثال: جیره گاو شیری ۲۵ لیتر") }
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = rationName.isNotBlank()
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(4.dp))
                Text("ذخیره جیره")
            }
        }
    }
}

@Composable
fun NutrientRow(name: String, actual: Double, required: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$name:",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${"%.2f".format(actual)} / ${"%.2f".format(required)}",
            style = MaterialTheme.typography.bodySmall,
            color = if (actual >= required * 0.95) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.error
        )
    }
}
