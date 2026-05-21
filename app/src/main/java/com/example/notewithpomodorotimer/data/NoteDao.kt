package com.example.notewithpomodorotimer.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Transaction
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotesWithCategories(): Flow<List<NoteWithCategory>>

    @Query("DELETE FROM notes WHERE categoryId = :categoryId")
    fun deleteNotesByCategoryId(categoryId: Int)

    @Query("DELETE FROM notes WHERE id IN (:noteIds)")
    fun deleteNotes(noteIds: List<Int>)

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :id")
    fun getNoteById(id: Int): NoteWithCategory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertNote(note: NoteEntity)

    @Update
    fun updateNote(note: NoteEntity)

    @Delete
    fun deleteNote(note: NoteEntity)

    // Category Operations
    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCategory(category: CategoryEntity)

    @Delete
    fun deleteCategory(category: CategoryEntity)
}
