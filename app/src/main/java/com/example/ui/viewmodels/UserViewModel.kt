package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()

    val userState: StateFlow<UserEntity?> = userDao.getUser()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun saveUser(name: String, studentClass: String, board: String, language: String) {
        viewModelScope.launch {
            val newUser = UserEntity(
                id = "current_user",
                name = name.trim(),
                studentClass = studentClass,
                board = board,
                language = language,
                createdAt = System.currentTimeMillis()
            )
            userDao.insertUser(newUser)
        }
    }

    fun updateUserProfile(studentClass: String, board: String, language: String) {
        val current = userState.value ?: return
        viewModelScope.launch {
            val updated = current.copy(
                studentClass = studentClass,
                board = board,
                language = language
            )
            userDao.insertUser(updated)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userDao.deleteUser("current_user")
        }
    }
}
