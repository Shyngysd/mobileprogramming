package com.example.mobileprogramming.data.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val isDarkTheme: Flow<Boolean>
    val sortMode: Flow<String>
    val userName: Flow<String>
    val userPhone: Flow<String>
    val userEmail: Flow<String>

    suspend fun saveDarkTheme(isDarkTheme: Boolean)
    suspend fun saveSortMode(sortMode: String)
    suspend fun saveUserName(name: String)
    suspend fun saveUserPhone(phone: String)
    suspend fun saveUserEmail(email: String)
    suspend fun clearAll()
}
