package com.example.notewithpomodorotimer

import android.app.Application
import com.example.notewithpomodorotimer.data.AppDatabase

class NoteApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
