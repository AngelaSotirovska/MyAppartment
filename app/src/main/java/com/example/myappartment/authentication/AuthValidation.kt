package com.example.myappartment.authentication

internal data class SignupInput(val username: String, val email: String, val password: String)

internal object AuthValidation {
    private val emailRegex = Regex("^\\S+@\\S+\\.\\S+$")
    private const val MISSING_DATA = "Please fill in all the data"

    fun signupEnabled(username: String, email: String, password: String): Boolean =
        username.trim().isNotEmpty() && email.trim().isNotEmpty() && password.trim().isNotEmpty()

    fun signupInput(username: String, email: String, password: String): SignupInput =
        SignupInput(username.trim(), email.trim(), password)

    fun loginEmailValid(email: String): Boolean = emailRegex.matches(email)

    fun loginPasswordPresent(password: String): Boolean = password.isNotEmpty()

    fun loginEnabled(isEmailValid: Boolean, isPasswordPresent: Boolean): Boolean =
        isEmailValid && isPasswordPresent

    fun signupError(username: String, email: String, password: String): String? =
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) MISSING_DATA else null

    fun loginError(email: String, password: String): String? =
        if (email.isEmpty() || password.isEmpty()) MISSING_DATA else null
}
