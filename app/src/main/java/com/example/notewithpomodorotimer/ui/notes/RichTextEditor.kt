package com.example.notewithpomodorotimer.ui.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun RichTextEditor(
    blocks: List<Block>,
    onBlocksChange: (List<Block>) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeBlockIndex by remember { mutableStateOf<Int?>(null) }
    
    // Formatting Toolbar
    Column(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            itemsIndexed(blocks) { index, block ->
                BlockItem(
                    block = block,
                    index = index,
                    isFocused = activeBlockIndex == index,
                    onFocus = { activeBlockIndex = index },
                    onContentChange = { newContent ->
                        val newBlocks = blocks.toMutableList()
                        newBlocks[index] = newBlocks[index].copy(content = newContent)
                        onBlocksChange(newBlocks)
                    },
                    onCheckedChange = { isChecked ->
                        val newBlocks = blocks.toMutableList()
                        newBlocks[index] = newBlocks[index].copy(isChecked = isChecked)
                        onBlocksChange(newBlocks)
                    },
                    onEnterPressed = {
                        val newBlocks = blocks.toMutableList()
                        val newBlock = Block(type = if (block.type == BlockType.CHECKBOX) BlockType.CHECKBOX else BlockType.TEXT)
                        newBlocks.add(index + 1, newBlock)
                        onBlocksChange(newBlocks)
                        activeBlockIndex = index + 1
                    }
                )
            }
        }

        // Toolbar
        if (activeBlockIndex != null) {
            val currentBlock = blocks.getOrNull(activeBlockIndex!!)
            if (currentBlock != null) {
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ToolbarIcon(
                            icon = Icons.Filled.TextFields,
                            isSelected = currentBlock.type == BlockType.TEXT,
                            onClick = {
                                val newBlocks = blocks.toMutableList()
                                newBlocks[activeBlockIndex!!] = currentBlock.copy(type = BlockType.TEXT)
                                onBlocksChange(newBlocks)
                            }
                        )
                        ToolbarIcon(
                            icon = Icons.Filled.Title,
                            isSelected = currentBlock.type == BlockType.HEADER_1,
                            onClick = {
                                val newBlocks = blocks.toMutableList()
                                newBlocks[activeBlockIndex!!] = currentBlock.copy(type = BlockType.HEADER_1)
                                onBlocksChange(newBlocks)
                            }
                        )
                        ToolbarIcon(
                            icon = Icons.Filled.FormatListBulleted,
                            isSelected = currentBlock.type == BlockType.BULLET,
                            onClick = {
                                val newBlocks = blocks.toMutableList()
                                newBlocks[activeBlockIndex!!] = currentBlock.copy(type = BlockType.BULLET)
                                onBlocksChange(newBlocks)
                            }
                        )
                        ToolbarIcon(
                            icon = Icons.Filled.FormatListNumbered,
                            isSelected = currentBlock.type == BlockType.NUMBER,
                            onClick = {
                                val newBlocks = blocks.toMutableList()
                                newBlocks[activeBlockIndex!!] = currentBlock.copy(type = BlockType.NUMBER)
                                onBlocksChange(newBlocks)
                            }
                        )
                        ToolbarIcon(
                            icon = Icons.Filled.CheckBox,
                            isSelected = currentBlock.type == BlockType.CHECKBOX,
                            onClick = {
                                val newBlocks = blocks.toMutableList()
                                newBlocks[activeBlockIndex!!] = currentBlock.copy(type = BlockType.CHECKBOX)
                                onBlocksChange(newBlocks)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToolbarIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White
        )
    ) {
        Icon(icon, contentDescription = null)
    }
}

@Composable
fun BlockItem(
    block: Block,
    index: Int,
    isFocused: Boolean,
    onFocus: () -> Unit,
    onContentChange: (String) -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    onEnterPressed: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            delay(50) // Allow composition to settle
            try {
                focusRequester.requestFocus()
            } catch (e: Exception) {}
        }
    }

    val textStyle = when (block.type) {
        BlockType.HEADER_1 -> TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        BlockType.HEADER_2 -> TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        BlockType.HEADER_3 -> TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        else -> TextStyle(fontSize = 18.sp, color = Color.White.copy(alpha = 0.9f))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Prefix indicator
        when (block.type) {
            BlockType.BULLET -> {
                Text("•", color = Color.White, fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
            }
            BlockType.NUMBER -> {
                Text("${index + 1}.", color = Color.White, fontSize = 18.sp, modifier = Modifier.padding(end = 8.dp, top = 2.dp))
            }
            BlockType.CHECKBOX -> {
                Checkbox(
                    checked = block.isChecked,
                    onCheckedChange = { onCheckedChange(it) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            else -> {}
        }

        BasicTextField(
            value = block.content,
            onValueChange = { newValue ->
                if (newValue.contains("\n")) {
                    onEnterPressed()
                } else {
                    onContentChange(newValue)
                }
            },
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { if (it.isFocused) onFocus() }
                .padding(top = if (block.type == BlockType.CHECKBOX) 12.dp else 0.dp),
            textStyle = textStyle,
            cursorBrush = SolidColor(Color.White),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (block.content.isEmpty() && index == 0) {
                        Text(
                            "Type something...",
                            color = Color.White.copy(alpha = 0.3f),
                            style = textStyle
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
