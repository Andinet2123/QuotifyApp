package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedQuoteDao {
    @Query("SELECT * FROM saved_quotes ORDER BY timestamp DESC")
    fun getAllSavedQuotes(): Flow<List<SavedQuote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedQuote(savedQuote: SavedQuote)

    @Query("DELETE FROM saved_quotes WHERE text = :text")
    suspend fun deleteSavedQuoteByText(text: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_quotes WHERE text = :text)")
    fun isQuoteSavedFlow(text: String): Flow<Boolean>
}
