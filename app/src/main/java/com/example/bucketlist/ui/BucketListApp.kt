package com.example.bucketlist.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.bucketlist.data.BucketItemEntity
import com.example.bucketlist.data.Priority

private val RazerGreen = Color(0xFF44D62C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BucketListApp(viewModel: BucketListViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddCategory by remember { mutableStateOf(false) }
    var showAddItem by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Bucket List",
                        color = RazerGreen,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showAddCategory = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Category", tint = RazerGreen)
                    }
                    IconButton(onClick = { showAddItem = true }) {
                        Icon(Icons.Default.Check, contentDescription = "Add Item", tint = RazerGreen)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::setSearch,
                label = { Text("Search items, notes, hashtags") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.showCompleted,
                    onClick = viewModel::toggleCompleted,
                    label = { Text(if (uiState.showCompleted) "Showing Completed" else "Hiding Completed") }
                )
                FilterChip(
                    selected = uiState.selectedCategoryId == null,
                    onClick = { viewModel.setCategory(null) },
                    label = { Text("All") }
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(horizontalAlignment = Alignment.Start) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.categories.forEach { category ->
                            AssistChip(
                                onClick = { viewModel.setCategory(category.id) },
                                label = { Text(category.name) },
                                colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                                    labelColor = if (uiState.selectedCategoryId == category.id) Color.White else RazerGreen,
                                    containerColor = if (uiState.selectedCategoryId == category.id) RazerGreen else Color(0xFFF4FFF1)
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                items(uiState.items, key = { it.id }) { item ->
                    BucketItemCard(
                        item = item,
                        onToggleComplete = { viewModel.toggleComplete(item) },
                        onDelete = { viewModel.deleteItem(item) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }

    if (showAddCategory) {
        AddCategoryDialog(
            onDismiss = { showAddCategory = false },
            onSave = {
                viewModel.addCategory(it)
                showAddCategory = false
            }
        )
    }

    if (showAddItem) {
        AddItemDialog(
            categories = uiState.categories,
            onDismiss = { showAddItem = false },
            onSave = { title, categoryId, subcategory, notes, photoUri, priority, hashtags, progress ->
                viewModel.addItem(title, categoryId, subcategory, notes, photoUri, priority, hashtags, progress)
                showAddItem = false
            }
        )
    }
}

@Composable
private fun BucketItemCard(item: BucketItemEntity, onToggleComplete: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = item.completed, onCheckedChange = { onToggleComplete() })
                Column(Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.SemiBold)
                    if (item.subcategory.isNotBlank()) {
                        Text("Subcategory: ${item.subcategory}", color = RazerGreen)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
            if (item.notes.isNotBlank()) Text(item.notes, color = Color(0xFF333333))
            if (!item.photoUri.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = item.photoUri,
                    contentDescription = "Item photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Priority: ${item.priority}", color = RazerGreen)
            if (item.hashtags.isNotBlank()) Text(item.hashtags, color = Color(0xFF4F4F4F))
            Spacer(Modifier.height(4.dp))
            Text("Progress: ${item.progress}%", fontWeight = FontWeight.Medium)
            LinearProgressIndicator(
                progress = { item.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = RazerGreen,
                trackColor = Color(0xFFEFF7EC)
            )
        }
    }
}

@Composable
private fun AddCategoryDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category", color = RazerGreen) },
        text = {
            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Category name") })
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddItemDialog(
    categories: List<com.example.bucketlist.data.CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (String, Long, String, String, String?, Priority, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subcategory by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf(0f) }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var selectedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.id ?: 0L) }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        photoUri = uri?.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Bucket Item", color = RazerGreen) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Name") })
                OutlinedTextField(value = subcategory, onValueChange = { subcategory = it }, label = { Text("Subcategory") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
                OutlinedTextField(value = hashtags, onValueChange = { hashtags = it }, label = { Text("Hashtags") })

                Text("Progress: ${progress.toInt()}%", color = RazerGreen)
                Slider(value = progress, onValueChange = { progress = it }, valueRange = 0f..100f)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Priority.entries.forEach {
                        FilterChip(selected = priority == it, onClick = { priority = it }, label = { Text(it.name) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach {
                        FilterChip(
                            selected = selectedCategoryId == it.id,
                            onClick = { selectedCategoryId = it.id },
                            label = { Text(it.name) }
                        )
                    }
                }

                OutlinedButton(onClick = { picker.launch("image/*") }) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (photoUri == null) "Upload Photo" else "Photo Selected")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (selectedCategoryId != 0L) {
                    onSave(title, selectedCategoryId, subcategory, notes, photoUri, priority, hashtags, progress.toInt())
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
