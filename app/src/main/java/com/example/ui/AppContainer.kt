package com.example.ui

import android.content.Context
import com.example.data.local.GpaDatabase
import com.example.data.repository.GpaRepository

class AppContainer(context: Context) {
    private val database: GpaDatabase = GpaDatabase.getInstance(context)
    val repository: GpaRepository = GpaRepository(database)
}
