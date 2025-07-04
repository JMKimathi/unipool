package com.example.unipool.auth

sealed class AuthUiState {
    object Uninitialized : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}