package com.yariration.presentation.screens.animalinfo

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
import androidx.compose.ui.unit.dp
import com.yariration.data.local.entities.AnimalInfo
import com.yariration.presentation.viewmodel.AnimalInfoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalInfoScreen(
    viewModel: AnimalInfoViewModel,
    onNavigateBack: () -> Unit
) {
    val animalList by viewModel.animalList.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAnimal by remember { mutableStateOf<AnimalInfo?>(null) }
    var animalToDelete by remember { mutableStateOf<AnimalInfo?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مدیریت دام‌ها") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Icon(Icons.Default.Add, "افزودن دام")
            }
        }
    ) { padding ->
        if (animalList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Default.Pets,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Text(
                        "هنوز دامی اضافه نشده",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "برای شروع، دام خود را اضافه کنید",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(animalList) { animal ->
                    AnimalInfoCard(
                        animal = animal,
                        onEdit = { editingAnimal = animal },
                        onDelete = { animalToDelete = animal }
                    )
                }
            }
        }

        // Add Dialog
        if (showAddDialog) {
            AnimalInfoDialog(
                animal = null,
                onDismiss = { showAddDialog = false },
                onSave = { animal ->
                    viewModel.addAnimal(animal)
                    showAddDialog = false
                }
            )
        }

        // Edit Dialog
        if (editingAnimal != null) {
            AnimalInfoDialog(
                animal = editingAnimal,
                onDismiss = { editingAnimal = null },
                onSave = { animal ->
                    viewModel.updateAnimal(animal)
                    editingAnimal = null
                }
            )
        }

        // Delete Confirmation
        if (animalToDelete != null) {
            AlertDialog(
                onDismissRequest = { animalToDelete = null },
                title = { Text("حذف دام") },
                text = { Text("آیا از حذف ${animalToDelete!!.name} اطمینان دارید؟") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteAnimal(animalToDelete!!)
                            animalToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("حذف")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { animalToDelete = null }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

@Composable
fun AnimalInfoCard(
    animal: AnimalInfo,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = animal.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = animal.animalType,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, "ویرایش")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            "حذف",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            // Animal details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem("وزن", "${animal.weight} کیلوگرم")
                DetailItem("سن", "${animal.age} ماه")
            }

            if (animal.productionLevel > 0) {
                Spacer(Modifier.height(8.dp))
                DetailItem("سطح تولید", animal.productionLevel.toString())
            }

            if (animal.gestationStage.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                DetailItem("مرحله آبستنی", animal.gestationStage)
            }

            if (animal.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "یادداشت:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = animal.notes,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalInfoDialog(
    animal: AnimalInfo?,
    onDismiss: () -> Unit,
    onSave: (AnimalInfo) -> Unit
) {
    var name by remember { mutableStateOf(animal?.name ?: "") }
    var animalType by remember { mutableStateOf(animal?.animalType ?: "گاو شیری") }
    var weight by remember { mutableStateOf(animal?.weight?.toString() ?: "") }
    var age by remember { mutableStateOf(animal?.age?.toString() ?: "") }
    var productionLevel by remember { mutableStateOf(animal?.productionLevel?.toString() ?: "") }
    var gestationStage by remember { mutableStateOf(animal?.gestationStage ?: "") }
    var notes by remember { mutableStateOf(animal?.notes ?: "") }
    var expanded by remember { mutableStateOf(false) }

    val animalTypes = listOf(
        "گاو شیری",
        "گاو گوشتی",
        "گوسفند",
        "بز",
        "مرغ تخم‌گذار",
        "جوجه گوشتی",
        "بوقلمون"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (animal == null) "افزودن دام جدید" else "ویرایش دام") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام دام") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = animalType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("نوع دام") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            animalTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        animalType = type
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("وزن (کیلوگرم)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("سن (ماه)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = productionLevel,
                        onValueChange = { productionLevel = it },
                        label = { Text("سطح تولید (اختیاری)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        placeholder = { Text("مثال: 25 (لیتر شیر)") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = gestationStage,
                        onValueChange = { gestationStage = it },
                        label = { Text("مرحله آبستنی (اختیاری)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("مثال: 7 ماهه") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("یادداشت (اختیاری)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newAnimal = AnimalInfo(
                        id = animal?.id ?: 0,
                        name = name,
                        animalType = animalType,
                        weight = weight.toDoubleOrNull() ?: 0.0,
                        age = age.toIntOrNull() ?: 0,
                        productionLevel = productionLevel.toDoubleOrNull() ?: 0.0,
                        gestationStage = gestationStage,
                        notes = notes,
                        createdAt = animal?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(newAnimal)
                },
                enabled = name.isNotBlank() && weight.toDoubleOrNull() != null && age.toIntOrNull() != null
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}
