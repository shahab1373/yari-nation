package com.yariration.presentation.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.yariration.R
import com.yariration.presentation.navigation.Screen

/**
 * صفحه اصلی با منوی دسترسی سریع
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    
    val menuItems = listOf(
        MenuItem(
            title = stringResource(R.string.menu_formulation),
            icon = Icons.Default.Add,
            route = Screen.Formulation.route,
            description = "فرمولاسیون جیره جدید"
        ),
        MenuItem(
            title = stringResource(R.string.menu_ingredients),
            icon = Icons.Default.List,
            route = Screen.Ingredients.route,
            description = "بانک مواد اولیه"
        ),
        MenuItem(
            title = stringResource(R.string.menu_animal_info),
            icon = Icons.Default.Favorite,
            route = Screen.AnimalInfo.route,
            description = "اطلاعات دام"
        ),
        MenuItem(
            title = stringResource(R.string.menu_requirements),
            icon = Icons.Default.Check,
            route = Screen.Requirements.route,
            description = "استانداردها و نیازها"
        ),
        MenuItem(
            title = "تاریخچه جیره‌ها",
            icon = Icons.Default.History,
            route = Screen.History.route,
            description = "مشاهده جیره‌های ذخیره شده"
        ),
        MenuItem(
            title = "گزارشات",
            icon = Icons.Default.Assessment,
            route = Screen.Reports.route,
            description = "خروجی PDF و Excel"
        ),
        MenuItem(
            title = stringResource(R.string.menu_backup),
            icon = Icons.Default.Build,
            route = Screen.Backup.route,
            description = "پشتیبان‌گیری"
        ),
        MenuItem(
            title = stringResource(R.string.menu_settings),
            icon = Icons.Default.Settings,
            route = Screen.Settings.route,
            description = "تنظیمات"
        )
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium
                    ) 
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
            // عنوان خوش‌آمدگویی
            Text(
                text = "سیستم فرمولاسیون علمی و اقتصادی جیره دام و طیور",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )
            
            // منوی اصلی
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(menuItems) { item ->
                    MenuCard(
                        item = item,
                        onClick = { 
                            navController.navigate(item.route)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuCard(
    item: MenuItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            if (item.description.isNotEmpty()) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val description: String = ""
)
