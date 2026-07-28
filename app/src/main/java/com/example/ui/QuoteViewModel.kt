package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Quote
import com.example.data.QuoteDatabase
import com.example.data.QuoteRepository
import com.example.data.PRESET_QUOTES
import com.example.data.SavedQuote
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class QuoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: QuoteRepository

    init {
        val database = QuoteDatabase.getDatabase(application)
        repository = QuoteRepository(database.savedQuoteDao())
    }

    // List of all saved quotes in local Room DB
    val savedQuotes: StateFlow<List<SavedQuote>> = repository.allSavedQuotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // The currently displayed random quote
    private val _currentQuote = MutableStateFlow<Quote>(getRandomQuoteInitial())
    val currentQuote: StateFlow<Quote> = _currentQuote.asStateFlow()

    // Observe whether the current quote is saved in favorites
    @OptIn(ExperimentalCoroutinesApi::class)
    val isCurrentQuoteSaved: StateFlow<Boolean> = _currentQuote
        .flatMapLatest { quote ->
            repository.isSaved(quote.text)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private fun getRandomQuoteInitial(): Quote {
        return PRESET_QUOTES[Random.nextInt(PRESET_QUOTES.size)]
    }

    // Retrieve a different random quote from the pool on button click
    fun nextQuote() {
        val current = _currentQuote.value
        // Ensure we pick a different quote than the current one to feel truly dynamic
        val remainingPool = PRESET_QUOTES.filter { it.text != current.text }
        if (remainingPool.isNotEmpty()) {
            _currentQuote.value = remainingPool[Random.nextInt(remainingPool.size)]
        } else {
            _currentQuote.value = PRESET_QUOTES[Random.nextInt(PRESET_QUOTES.size)]
        }
    }

    // Set a specific quote (e.g. from clicking on a saved quote in list)
    fun selectQuote(quote: Quote) {
        _currentQuote.value = quote
    }

    // Toggle save status
    fun toggleFavoriteCurrent() {
        viewModelScope.launch {
            val quote = _currentQuote.value
            val alreadySaved = isCurrentQuoteSaved.value
            if (alreadySaved) {
                repository.delete(quote.text)
            } else {
                repository.insert(SavedQuote(text = quote.text, author = quote.author))
            }
        }
    }

    // Toggle save status for any quote text/author
    fun toggleFavorite(text: String, author: String) {
        viewModelScope.launch {
            val isSavedNow = savedQuotes.value.any { it.text == text }
            if (isSavedNow) {
                repository.delete(text)
            } else {
                repository.insert(SavedQuote(text = text, author = author))
            }
        }
    }
}
