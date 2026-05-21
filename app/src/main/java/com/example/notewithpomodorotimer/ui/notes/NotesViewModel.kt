package com.example.notewithpomodorotimer.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.notewithpomodorotimer.data.NoteDao
import com.example.notewithpomodorotimer.data.NoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import com.example.notewithpomodorotimer.data.CategoryEntity
import com.example.notewithpomodorotimer.data.NoteWithCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val dao: NoteDao) : ViewModel() {

    private val allNotesRaw: StateFlow<List<NoteWithCategory>> = dao.getAllNotesWithCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val categories: StateFlow<List<CategoryEntity>> = dao.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val allNotes: StateFlow<List<NoteWithCategory>> = combine(allNotesRaw, _selectedCategoryId, _searchQuery) { notes, catId, query ->
        var filtered = notes
        if (catId != null) {
            filtered = filtered.filter { it.category?.id == catId }
        }
        if (query.isNotBlank()) {
            filtered = filtered.filter { 
                it.note.title.contains(query, ignoreCase = true) || it.note.content.contains(query, ignoreCase = true) 
            }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addCategory(name: String, colorIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertCategory(CategoryEntity(name = name, colorIndex = colorIndex))
        }
    }

    fun addNote(title: String, contentJson: String, categoryId: Int?) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertNote(NoteEntity(title = title, content = contentJson, categoryId = categoryId))
        }
    }

    fun updateNote(id: Int, title: String, contentJson: String, categoryId: Int?) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateNote(NoteEntity(id = id, title = title, content = contentJson, categoryId = categoryId))
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteNotes(listOf(noteId))
        }
    }

    fun deleteSelectedNotes(noteIds: Set<Int>) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteNotes(noteIds.toList())
        }
    }

    suspend fun getNoteById(id: Int): NoteWithCategory? {
        return kotlinx.coroutines.withContext(Dispatchers.IO) {
            dao.getNoteById(id)
        }
    }
}

class NotesViewModelFactory(private val dao: NoteDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotesViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
