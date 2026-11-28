package com.example.unipool.auth

object PasswordPolicy {
    data class Rule(val label: String, val isMet: (String) -> Boolean)

    val rules = listOf(
        Rule("At least 8 characters") { it.length >= 8 },
        Rule("An uppercase letter") { p -> p.any { it.isUpperCase() } },
        Rule("A lowercase letter") { p -> p.any { it.isLowerCase() } },
        Rule("A number") { p -> p.any { it.isDigit() } },
        Rule("A symbol, like ! @ # ?") { p -> p.any { !it.isLetterOrDigit() && !it.isWhitespace() } }
    )

    fun isValid(password: String) = rules.all { it.isMet(password) }

    // First rule the password breaks, as a message, or null if it passes
    fun problem(password: String): String? =
        rules.firstOrNull { !it.isMet(password) }
            ?.let { "Password needs ${it.label.replaceFirstChar { c -> c.lowercase() }}." }
}
