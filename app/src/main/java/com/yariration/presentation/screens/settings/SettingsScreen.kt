package com.yariration.presentation.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToBackup: () -> Unit
) {
    var showAboutDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تنظیمات") },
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "عمومی",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Backup,
                    title = "پشتیبان‌گیری و بازیابی",
                    subtitle = "مدیریت داده‌های برنامه",
                    onClick = onNavigateToBackup
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Language,
                    title = "زبان",
                    subtitle = "فارسی",
                    onClick = { /* Language selection - currently only Persian */ }
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                Text(
                    "داده‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Refresh,
                    title = "بازنشانی داده‌های اولیه",
                    subtitle = "بازگردانی مواد اولیه و استانداردها",
                    onClick = { /* Reset seed data */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Delete,
                    title = "پاک کردن تمام داده‌ها",
                    subtitle = "حذف کلیه اطلاعات برنامه",
                    onClick = { showClearDataDialog = true },
                    isDestructive = true
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                Text(
                    "درباره",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "درباره یاری راشن",
                    subtitle = "نسخه 1.0.0",
                    onClick = { showAboutDialog = true }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Description,
                    title = "راهنمای استفاده",
                    subtitle = "نحوه کار با برنامه",
                    onClick = { /* Show user guide */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Group,
                    title = "استانداردهای مرجع",
                    subtitle = "NRC, NASEM, Ross, Hy-Line",
                    onClick = { /* Show standards info */ }
                )
            }
        }

        // About Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                icon = {
                    Icon(
                        Icons.Default.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = { Text("یاری راشن") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "نرم‌افزار فرمولاسیون علمی و اقتصادی جیره دام و طیور",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "ویژگی‌ها:",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            "• فرمولاسیون خودکار با بهینه‌سازی Linear Programming\n" +
                                    "• بانک اطلاعاتی کامل مواد اولیه\n" +
                                    "• استانداردهای NRC/NASEM روز دنیا\n" +
                                    "• محاسبه دقیق هزینه جیره\n" +
                                    "• بررسی محدودیت‌های ایمنی\n" +
                                    "• خروجی PDF و Excel",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "نسخه: 1.0.0\n" +
                                    "تاریخ: آذر 1405",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showAboutDialog = false }) {
                        Text("بستن")
                    }
                }
            )
        }

        // Clear Data Dialog
        if (showClearDataDialog) {
            AlertDialog(
                onDismissRequest = { showClearDataDialog = false },
                icon = {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                title = { Text("پاک کردن تمام داده‌ها") },
                text = {
                    Text(
                        "این عملیات تمام جیره‌ها، دام‌ها، قیمت‌ها و تنظیمات شما را حذف می‌کند.\n\n" +
                                "این عملیات قابل بازگشت نیست!\n\n" +
                                "توصیه می‌شود قبل از این کار پشتیبان تهیه کنید.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // TODO: Implement clear all data
                            showClearDataDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("پاک کردن")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDataDialog = false }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isDestructive) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.primary
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isDestructive) 
                        MaterialTheme.colorScheme.error 
                    else 
                        MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
