package com.example.unipool.utils

// Turns raw network/Supabase errors into something a user can act on.
fun friendlyError(message: String?): String {
    val m = message.orEmpty()
    fun has(vararg words: String) = words.any { m.contains(it, ignoreCase = true) }
    return when {
        m.isBlank() -> "Something went wrong. Please try again."
        has("unable to resolve host", "unknownhost", "failed to connect",
            "no address associated", "network is unreachable", "connectexception") ->
            "No internet connection. Check your data or Wi-Fi and try again."
        has("timeout", "timed out") -> "The connection is slow. Please try again."
        has("unauthorized", "jwt expired", "invalid jwt") ->
            "Your session has expired. Please log in again."
        has("forbidden", "row-level security", "permission denied") ->
            "You don't have permission to do that."
        has("duplicate key") -> "That already exists."
        has("internal server error", "502", "503") ->
            "Our server had a problem. Try again in a moment."
        else -> "Something went wrong. Please try again."
    }
}
