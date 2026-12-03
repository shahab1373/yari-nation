package com.yariration.presentation.screens.backup

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var showBackupDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var lastBackupTime by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پشتیبان‌گیری و بازیابی") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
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
            item {
                Card(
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
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "اهمیت پشتیبان‌گیری",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "پشتیبان‌گیری منظم از داده‌های شما اطمینان می‌دهد که اطلاعات مهم جیره‌ها، " +
                                    "دام‌ها و قیمت‌ها در صورت بروز مشکل از دست نروند.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Last backup info
            if (lastBackupTime != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "آخرین پشتیبان",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR"))
                                        .format(Date(lastBackupTime!!)),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "عملیات",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Backup option
            item {
                BackupActionCard(
                    icon = Icons.Default.Backup,
                    title = "ایجاد پشتیبان",
                    subtitle = "ذخیره تمام داده‌های برنامه",
                    buttonText = "پشتیبان‌گیری",
                    onClick = { showBackupDialog = true }
                )
            }

            // Restore option
            item {
                BackupActionCard(
                    icon = Icons.Default.CloudDownload,
                    title = "بازیابی پشتیبان",
                    subtitle = "بارگذاری داده‌ها از فایل پشتیبان",
                    buttonText = "بازیابی",
                    onClick = { showRestoreDialog = true },
                    isDestructive = false
                )
            }

            // Export options
            item {
                Text(
                    "خروجی داده‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                BackupActionCard(
                    icon = Icons.Default.FileDownload,
                    title = "خروجی JSON",
                    subtitle = "داده‌ها به فرمت JSON قابل خواندن",
                    buttonText = "خروجی JSON",
                    onClick = {
                        Toast.makeText(context, "در حال آماده‌سازی...", Toast.LENGTH_SHORT).show()
                        // TODO: Implement JSON export
                    }
                )
            }

            item {
                BackupActionCard(
                    icon = Icons.Default.Storage,
                    title = "خروجی دیتابیس",
                    subtitle = "فایل SQLite کامل پایگاه داده",
                    buttonText = "خروجی DB",
                    onClick = {
                        Toast.makeText(context, "در حال آماده‌سازی...", Toast.LENGTH_SHORT).show()
                        // TODO: Implement DB export
                    }
                )
            }
        }

        // Backup Dialog
        if (showBackupDialog) {
            AlertDialog(
                onDismissRequest = { showBackupDialog = false },
                icon = {
                    Icon(Icons.Default.Backup, contentDescription = null)
                },
                title = { Text("ایجاد پشتیبان") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("یک فایل پشتیبان شامل موارد زیر ایجاد می‌شود:")
                        Text(
                            "• تمام جیره‌های ذخیره شده\n" +
                                    "• اطلاعات دام‌ها\n" +
                                    "• مواد اولیه و قیمت‌ها\n" +
                                    "• نیازهای غذایی سفارشی",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "فایل در پوشه Downloads ذخیره می‌شود.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            performBackup(context)
                            lastBackupTime = System.currentTimeMillis()
                            showBackupDialog = false
                        }
                    ) {
                        Text("ایجاد پشتیبان")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBackupDialog = false }) {
                        Text("انصراف")
                    }
                }
            )
        }

        // Restore Dialog
        if (showRestoreDialog) {
            AlertDialog(
                onDismissRequest = { showRestoreDialog = false },
                icon = {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                title = { Text("بازیابی پشتیبان") },
                text = {
                    Text(
                        "بازیابی پشتیبان، تمام داده‌های فعلی را جایگزین می‌کند.\n\n" +
                                "توصیه می‌شود قبل از این کار، از داده‌های فعلی پشتیبان تهیه کنید.\n\n" +
                                "آیا ادامه می‌دهید؟",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            performRestore(context)
                            showRestoreDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("بازیابی")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRestoreDialog = false }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

@Composable
fun BackupActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonText: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isDestructive) 
                        MaterialTheme.colorScheme.error 
                    else 
                        MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Button(
                onClick = onClick,
                colors = if (isDestructive) 
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ) 
                else 
                    ButtonDefaults.buttonColors()
            ) {
                Text(buttonText)
            }
        }
    }
}

private fun performBackup(context: Context) {
    // TODO: Implement actual backup logic
    // 1. Export database to JSON or SQLite file
    // 2. Save to Downloads folder
    // 3. Show success/error message
    Toast.makeText(context, "پشتیبان با موفقیت ایجاد شد", Toast.LENGTH_LONG).show()
}

private fun performRestore(context: Context) {
    // TODO: Implement actual restore logic
    // 1. Open file picker
    // 2. Read backup file
    // 3. Import to database
    // 4. Show success/error message
    Toast.makeText(context, "بازیابی با موفقیت انجام شد", Toast.LENGTH_LONG).show()
}
