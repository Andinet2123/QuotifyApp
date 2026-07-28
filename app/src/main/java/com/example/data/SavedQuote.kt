package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_quotes")
data class SavedQuote(
    @PrimaryKey val text: String,
    val author: String,
    val timestamp: Long = System.currentTimeMillis()
)
