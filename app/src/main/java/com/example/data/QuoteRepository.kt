package com.example.data

import kotlinx.coroutines.flow.Flow

class QuoteRepository(private val savedQuoteDao: SavedQuoteDao) {
    val allSavedQuotes: Flow<List<SavedQuote>> = savedQuoteDao.getAllSavedQuotes()

    suspend fun insert(quote: SavedQuote) {
        savedQuoteDao.insertSavedQuote(quote)
    }

    suspend fun delete(text: String) {
        savedQuoteDao.deleteSavedQuoteByText(text)
    }

    fun isSaved(text: String): Flow<Boolean> {
        return savedQuoteDao.isQuoteSavedFlow(text)
    }
}
