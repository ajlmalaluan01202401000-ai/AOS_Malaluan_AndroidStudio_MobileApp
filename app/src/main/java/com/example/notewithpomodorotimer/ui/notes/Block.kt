package com.example.notewithpomodorotimer.ui.notes

import java.util.UUID

enum class BlockType {
    TEXT, HEADER_1, HEADER_2, HEADER_3, BULLET, NUMBER, CHECKBOX
}

data class Block(
    val id: String = UUID.randomUUID().toString(),
    var type: BlockType = BlockType.TEXT,
    var content: String = "",
    var isChecked: Boolean = false
)
