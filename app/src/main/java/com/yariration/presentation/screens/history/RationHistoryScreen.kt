package com.yariration.presentation.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yariration.data.local.entities.Ration
import com.yariration.presentation.viewmodel.FormulationViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RationHistoryScreen(
    viewModel: FormulationViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val rationList by viewModel.rationList.collectAsState()
    var selectedRation by remember { mutableStateOf<Ration?>(null) }
    var rationToDelete by remember { mutableStateOf<Ration?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سابقه جیره‌ها") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { padding ->
        if (rationList.isEmpty()) {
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
                        Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Text(
                        "هنوز جیره‌ای ذخیره نشده",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "جیره‌های فرمولاسیون شده اینجا نمایش داده می‌شوند",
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
                items(rationList) { ration ->
                    RationCard(
                        ration = ration,
                        onClick = { selectedRation = ration },
                        onDelete = { rationToDelete = ration }
                    )
                }
            }
        }

        // Detail Dialog
        if (selectedRation != null) {
            RationDetailDialog(
                ration = selectedRation!!,
                onDismiss = { selectedRation = null }
            )
        }

        // Delete Confirmation
        if (rationToDelete != null) {
            AlertDialog(
                onDismissRequest = { rationToDelete = null },
                title = { Text("حذف جیره") },
                text = { Text("آیا از حذف ${rationToDelete!!.name} اطمینان دارید؟") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteRation(rationToDelete!!.id)
                            rationToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("حذف")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { rationToDelete = null }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

@Composable
fun RationCard(
    ration: Ration,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR")) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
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
                        text = ration.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = dateFormat.format(Date(ration.createdAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        "حذف",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "نوع دام",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = ration.animalType,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "هزینه (۱۰۰ کیلو)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "${"%.0f".format(ration.totalCostPer100Kg)} تومان",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (ration.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = ration.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun RationDetailDialog(
    ration: Ration,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ration.name) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            DetailRow("نوع دام", ration.animalType)
                            DetailRow("روش فرمولاسیون", ration.formulationMethod)
                            DetailRow("تاریخ", dateFormat.format(Date(ration.createdAt)))
                        }
                    }
                }

                item {
                    Text(
                        "اطلاعات تغذیه‌ای",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                item {
                    NutritionalInfoCard(
                        label = "پروتئین خام (CP)",
                        actual = ration.actualCP,
                        required = ration.requiredCP
                    )
                }

                item {
                    NutritionalInfoCard(
                        label = "انرژی (ME)",
                        actual = ration.actualME,
                        required = ration.requiredME
                    )
                }

                item {
                    NutritionalInfoCard(
                        label = "کلسیم (Ca)",
                        actual = ration.actualCalcium,
                        required = ration.requiredCalcium
                    )
                }

                item {
                    NutritionalInfoCard(
                        label = "فسفر (P)",
                        actual = ration.actualPhosphorus,
                        required = ration.requiredPhosphorus
                    )
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "هزینه کل (۱۰۰ کیلو)",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "${"%.0f".format(ration.totalCostPer100Kg)} تومان",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (ration.notes.isNotBlank()) {
                    item {
                        Text(
                            "یادداشت",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    item {
                        Text(
                            ration.notes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("بستن")
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun NutritionalInfoCard(
    label: String,
    actual: Double,
    required: Double
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${"%.2f".format(actual)} / ${"%.2f".format(required)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                val percentage = (actual / required * 100).toInt()
                val color = when {
                    percentage >= 95 -> MaterialTheme.colorScheme.primary
                    percentage >= 85 -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.error
                }
                Icon(
                    if (percentage >= 95) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = color
                )
            }
        }
    }
}
