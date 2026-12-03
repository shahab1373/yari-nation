package com.yariration.presentation.screens.requirements

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yariration.presentation.viewmodel.RequirementsViewModel

/**
 * صفحه استانداردهای تغذیه‌ای
 * نمایش نیازهای غذایی برای گونه‌ها و مراحل مختلف
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequirementsScreen(
    viewModel: RequirementsViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val requirements by viewModel.requirements.collectAsState()
    val selectedSpecies by viewModel.selectedSpecies.collectAsState()
    val availableSpecies = listOf(
        "DAIRY_CATTLE" to "گاو شیری",
        "BEEF_CATTLE" to "گاو گوشتی",
        "SHEEP" to "گوسفند",
        "LAYER" to "مرغ تخم‌گذار",
        "BROILER" to "جوجه گوشتی"
    )

    LaunchedEffect(Unit) {
        viewModel.loadRequirements()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("استانداردهای تغذیه‌ای") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // فیلتر گونه
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "انتخاب گونه:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    var expanded by remember { mutableStateOf(false) }
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = availableSpecies.find { it.first == selectedSpecies }?.second ?: "همه",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("گونه") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("همه") },
                                onClick = {
                                    viewModel.filterBySpecies(null)
                                    expanded = false
                                }
                            )
                            availableSpecies.forEach { (code, name) ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        viewModel.filterBySpecies(code)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // لیست استانداردها
            if (requirements.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("در حال بارگذاری استانداردها...")
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(requirements) { requirement ->
                        RequirementCard(requirement)
                    }
                }
            }
        }
    }
}

@Composable
fun RequirementCard(requirement: RequirementItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // عنوان
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = requirement.speciesNameFa,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (requirement.stage.isNotEmpty()) {
                        Text(
                            text = requirement.stage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = requirement.standard,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            // پارامترهای تغذیه‌ای
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RequirementRow("پروتئین خام (CP)", "${requirement.cpMin}-${requirement.cpMax}%")
                RequirementRow("انرژی (ME)", "${requirement.meMin}-${requirement.meMax} Mcal/kg")
                if (requirement.neMin > 0) {
                    RequirementRow("انرژی خالص (NE)", "${requirement.neMin}-${requirement.neMax} Mcal/kg")
                }
                RequirementRow("کلسیم (Ca)", "${requirement.caMin}-${requirement.caMax}%")
                RequirementRow("فسفر (P)", "${requirement.pMin}-${requirement.pMax}%")
                if (requirement.ndfMax > 0) {
                    RequirementRow("NDF", "حداکثر ${requirement.ndfMax}%")
                }
                if (requirement.adfMax > 0) {
                    RequirementRow("ADF", "حداکثر ${requirement.adfMax}%")
                }
                if (requirement.lysMin > 0) {
                    RequirementRow("لیزین", "${requirement.lysMin}%+")
                }
                if (requirement.metMin > 0) {
                    RequirementRow("متیونین", "${requirement.metMin}%+")
                }
            }

            // توضیحات
            if (requirement.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = requirement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun RequirementRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// Data class برای نمایش
data class RequirementItem(
    val id: Long,
    val species: String,
    val speciesNameFa: String,
    val stage: String,
    val standard: String,
    val cpMin: Double,
    val cpMax: Double,
    val meMin: Double,
    val meMax: Double,
    val neMin: Double,
    val neMax: Double,
    val caMin: Double,
    val caMax: Double,
    val pMin: Double,
    val pMax: Double,
    val ndfMax: Double,
    val adfMax: Double,
    val lysMin: Double,
    val metMin: Double,
    val description: String
)
