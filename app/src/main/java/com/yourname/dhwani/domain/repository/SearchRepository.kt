package com.yourname.dhwani.domain.repository

import com.yourname.dhwani.domain.model.SearchResult

interface SearchRepository {
    suspend fun search(query: String): SearchResult
}
