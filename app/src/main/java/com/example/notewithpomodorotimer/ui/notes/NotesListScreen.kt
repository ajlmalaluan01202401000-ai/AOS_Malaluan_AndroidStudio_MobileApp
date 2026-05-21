package com.example.notewithpomodorotimer.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notewithpomodorotimer.data.NoteWithCategory
import com.example.notewithpomodorotimer.ui.theme.NoteColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.notewithpomodorotimer.data.CategoryEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    viewModel: NotesViewModel,
    onNavigateToEdit: (Int?) -> Unit
) {
    val notes by viewModel.allNotes.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedNoteIds by remember { mutableStateOf(setOf<Int>()) }

    if (showCreateDialog) {
        CreateCategoryDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, colorIndex ->
                viewModel.addCategory(name, colorIndex)
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    if (isSelectionMode) {
                        Text("${selectedNoteIds.size} Selected", fontWeight = FontWeight.Bold, color = Color.White)
                    } else if (isSearchActive) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text("Search notes...", color = Color.White.copy(alpha = 0.5f)) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text("My Notes", fontWeight = FontWeight.Bold) 
                    }
                },
                navigationIcon = {
                    if (isSelectionMode) {
                        IconButton(onClick = { 
                            isSelectionMode = false
                            selectedNoteIds = emptySet()
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = Color.White)
                        }
                    }
                },
                actions = {
                    if (isSelectionMode) {
                        IconButton(onClick = { 
                            if (selectedNoteIds.isNotEmpty()) {
                                viewModel.deleteSelectedNotes(selectedNoteIds)
                                isSelectionMode = false
                                selectedNoteIds = emptySet()
                            }
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    } else {
                        IconButton(onClick = { isSelectionMode = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Select to Delete", tint = Color.White)
                        }
                        IconButton(onClick = { 
                            isSearchActive = !isSearchActive 
                            if (!isSearchActive) viewModel.updateSearchQuery("")
                        }) {
                            Icon(if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search, contentDescription = "Search", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToEdit(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Note")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category Row
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    TagChip(
                        text = "All Notes",
                        isSelected = selectedCategoryId == null,
                        colorIndex = 0,
                        onClick = { viewModel.selectCategory(null) }
                    )
                }
                items(categories) { category ->
                    val isSelected = selectedCategoryId == category.id
                    TagChip(
                        text = category.name,
                        isSelected = isSelected,
                        colorIndex = category.colorIndex,
                        onClick = { viewModel.selectCategory(category.id) }
                    )
                }
                item {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.DarkGray)
                            .clickable { showCreateDialog = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No notes found.", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalItemSpacing = 16.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    items(notes) { noteWithCat ->
                        val isSelected = selectedNoteIds.contains(noteWithCat.note.id)
                        NoteItem(
                            noteWithCat = noteWithCat,
                            isSelected = isSelected,
                            isSelectionMode = isSelectionMode,
                            onClick = { 
                                if (isSelectionMode) {
                                    selectedNoteIds = if (isSelected) {
                                        selectedNoteIds - noteWithCat.note.id
                                    } else {
                                        selectedNoteIds + noteWithCat.note.id
                                    }
                                } else {
                                    onNavigateToEdit(noteWithCat.note.id) 
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TagChip(text: String, isSelected: Boolean, colorIndex: Int, onClick: () -> Unit) {
    val bgColor = if (isSelected) Color.White else MaterialTheme.colorScheme.surface
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun NoteItem(
    noteWithCat: NoteWithCategory,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit
) {
    val note = noteWithCat.note
    val category = noteWithCat.category
    val backgroundColor = NoteColors.getOrElse(category?.colorIndex ?: 0) { NoteColors.first() }
    
    val formatter = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    val dateString = formatter.format(Date(note.timestamp))

    val previewContent = remember(note.content) {
        try {
            val gson = com.google.gson.Gson()
            val type = object : com.google.gson.reflect.TypeToken<List<com.example.notewithpomodorotimer.ui.notes.Block>>() {}.type
            val blocks: List<com.example.notewithpomodorotimer.ui.notes.Block> = gson.fromJson(note.content, type)
            val text = blocks.joinToString(" ") { it.content }.trim()
            if (text.isEmpty()) "No content..." else text
        } catch (e: Exception) {
            if (note.content.isBlank()) "No content..." else note.content
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(
                if (isSelected) Modifier.border(4.dp, Color.White, RoundedCornerShape(16.dp)) 
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
        // Tag in top right
        if (category != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = category.name,
                    color = backgroundColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = note.title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = previewContent,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 14.sp,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = dateString,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )
    }
}
}

@Composable
fun CreateCategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, colorIndex: Int) -> Unit
) {
    var categoryName by remember { mutableStateOf("") }
    var selectedColorIndex by remember { mutableStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category") },
        text = {
            Column {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    label = { Text("Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Color")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NoteColors.size) { index ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NoteColors[index])
                                .clickable { selectedColorIndex = index }
                                .padding(4.dp)
                        ) {
                            if (selectedColorIndex == index) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (categoryName.isNotBlank()) {
                        onCreate(categoryName.trim(), selectedColorIndex)
                        onDismiss()
                    }
                }
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
