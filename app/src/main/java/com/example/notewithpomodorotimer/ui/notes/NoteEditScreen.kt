package com.example.notewithpomodorotimer.ui.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notewithpomodorotimer.data.CategoryEntity
import com.example.notewithpomodorotimer.ui.theme.NoteColors
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    noteId: Int?,
    viewModel: NotesViewModel,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var blocks by remember { mutableStateOf(listOf(Block())) }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var timestamp by remember { mutableStateOf(System.currentTimeMillis()) }

    val categories by viewModel.categories.collectAsState()
    val gson = Gson()

    LaunchedEffect(noteId) {
        if (noteId != null) {
            val noteWithCat = viewModel.getNoteById(noteId)
            if (noteWithCat != null) {
                title = noteWithCat.note.title
                selectedCategoryId = noteWithCat.note.categoryId
                timestamp = noteWithCat.note.timestamp
                try {
                    val type = object : TypeToken<List<Block>>() {}.type
                    blocks = gson.fromJson(noteWithCat.note.content, type)
                    if (blocks.isEmpty()) blocks = listOf(Block())
                } catch (e: Exception) {
                    blocks = listOf(Block(content = noteWithCat.note.content))
                }
            }
        }
    }

    val selectedCategory = categories.find { it.id == selectedCategoryId }
    val backgroundColor = NoteColors.getOrElse(selectedCategory?.colorIndex ?: 0) { NoteColors.first() }
    val formatter = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.getDefault())
    val dateString = formatter.format(Date(timestamp))

    var showCategoryPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val contentJson = gson.toJson(blocks)
                        if (title.isNotBlank() || blocks.any { it.content.isNotBlank() }) {
                            if (noteId == null) {
                                viewModel.addNote(title, contentJson, selectedCategoryId)
                            } else {
                                viewModel.updateNote(noteId, title, contentJson, selectedCategoryId)
                            }
                        }
                        onNavigateBack()
                    }) {
                        Icon(Icons.Filled.Check, contentDescription = "Save Note", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor
                )
            )
        },
        containerColor = backgroundColor,
        // We use WindowInsets to ensure Toolbar floats above keyboard
        contentWindowInsets = WindowInsets.ime
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Title Field
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (title.isEmpty()) {
                            Text(
                                text = "Title",
                                style = TextStyle(
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        innerTextField()
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Timestamp & Category Trigger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateString,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                    
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { showCategoryPicker = true }
                    ) {
                        Text(
                            text = selectedCategory?.name ?: "No Category",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Rich Text Editor
                RichTextEditor(
                    blocks = blocks,
                    onBlocksChange = { blocks = it },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (showCategoryPicker) {
        ModalBottomSheet(
            onDismissRequest = { showCategoryPicker = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Category", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { selectedCategoryId = null; showCategoryPicker = false },
                            label = { Text("None") }
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id; showCategoryPicker = false },
                            label = { Text(category.name) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

