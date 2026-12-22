package com.example.myappartment.authentication

import com.example.myappartment.authentication.screens.validateEmail
import com.example.myappartment.repositories.exception.ExceptionHandler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {
    private val missingData = "Please fill in all the data"

    @Test
    fun signupButtonRequiresEveryFieldToContainNonWhitespace() {
        val fields = listOf("", " ", "\t\n", "value")
        for (username in fields) for (email in fields) for (password in fields) {
            val expected = username.trim().isNotEmpty() &&
                email.trim().isNotEmpty() && password.trim().isNotEmpty()
            assertEquals(
                "username=[$username] email=[$email] password=[$password]",
                expected, AuthValidation.signupEnabled(username, email, password)
            )
        }
        assertTrue(AuthValidation.signupEnabled("user", "not an email", "x"))
    }

    @Test
    fun signupSubmissionTrimsUsernameAndEmailButPreservesPassword() {
        val input = AuthValidation.signupInput(" \t user \n", " email@example.com ", " pass \t")
        assertEquals(SignupInput("user", "email@example.com", " pass \t"), input)
        assertTrue(AuthValidation.signupEnabled(" \t user \n", " email@example.com ", " pass \t"))
        assertNull(AuthValidation.signupError(input.username, input.email, input.password))

        val whitespace = AuthValidation.signupInput(" ", "\t", "  ")
        assertEquals(SignupInput("", "", "  "), whitespace)
        assertFalse(AuthValidation.signupEnabled(" ", "\t", "  "))
        assertEquals(missingData, AuthValidation.signupError(whitespace.username, whitespace.email, whitespace.password))
    }

    @Test
    fun signupRepositoryCheckRejectsOnlyEmptyFields() {
        val fields = listOf("", " ", "value")
        for (username in fields) for (email in fields) for (password in fields) {
            val expected = if (username.isEmpty() || email.isEmpty() || password.isEmpty()) missingData else null
            assertEquals(
                "username=[$username] email=[$email] password=[$password]",
                expected, AuthValidation.signupError(username, email, password)
            )
        }
        assertNull(AuthValidation.signupError("user", "bad email", "x"))
    }

    @Test
    fun loginEmailUsesExistingPatternWithoutTrimming() {
        val valid = listOf("a@b.c", "user+tag@example.com", "a@b@c.d", "a@b.c.d")
        val invalid = listOf("", "a", "a@b", "@b.c", "a@.c", "a@b.", " a@b.c", "a@b.c ", "a b@c.d", "a@b.\nc")
        valid.forEach { assertTrue(it, validateEmail(it)) }
        invalid.forEach { assertFalse(it, validateEmail(it)) }
    }

    @Test
    fun loginButtonPreservesInitialEmailStateAndPasswordWhitespaceBehavior() {
        // The screen starts with email-valid true until the email field changes.
        assertFalse(AuthValidation.loginEnabled(true, AuthValidation.loginPasswordPresent("")))
        assertTrue(AuthValidation.loginEnabled(true, AuthValidation.loginPasswordPresent(" ")))
        assertFalse(AuthValidation.loginEnabled(validateEmail(""), AuthValidation.loginPasswordPresent("password")))
        assertFalse(AuthValidation.loginEnabled(validateEmail("bad"), AuthValidation.loginPasswordPresent("password")))
        assertFalse(AuthValidation.loginEnabled(validateEmail("a@b.c"), AuthValidation.loginPasswordPresent("")))
        assertTrue(AuthValidation.loginEnabled(validateEmail("a@b.c"), AuthValidation.loginPasswordPresent(" ")))
    }

    @Test
    fun loginRepositoryCheckRejectsOnlyEmptyFields() {
        val fields = listOf("", " ", "value")
        for (email in fields) for (password in fields) {
            val expected = if (email.isEmpty() || password.isEmpty()) missingData else null
            assertEquals(
                "email=[$email] password=[$password]",
                expected, AuthValidation.loginError(email, password)
            )
        }
        assertNull(AuthValidation.loginError("bad email", "x"))
        assertNull(AuthValidation.loginError("user@example.com", "password"))
        assertEquals(
            "Please fill in all the data: ",
            ExceptionHandler.handleException(customMessage = AuthValidation.loginError("", "password")!!)
        )
    }

    @Test
    fun loginCanBeEnabledBeforeEmailIsEditedButRepositoryStillRejectsEmptyEmail() {
        assertTrue(AuthValidation.loginEnabled(true, AuthValidation.loginPasswordPresent("password")))
        assertEquals(missingData, AuthValidation.loginError("", "password"))
        assertTrue(AuthValidation.loginEnabled(validateEmail("user@example.com"), AuthValidation.loginPasswordPresent("password")))
        assertNull(AuthValidation.loginError("user@example.com", "password"))
    }
}
