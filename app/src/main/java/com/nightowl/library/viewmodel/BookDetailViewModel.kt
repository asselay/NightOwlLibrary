package com.nightowl.library.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.nightowl.library.data.model.Book
import com.nightowl.library.data.repository.LibraryRepository

class BookDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val bookId: Int = checkNotNull(savedStateHandle.get<Int>("bookId"))

    val book: Book? = LibraryRepository.getBook(bookId)
}