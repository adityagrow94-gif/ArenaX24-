package com.example.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

object AuthValidation {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your email address."
            trimmed.length > 150 -> "Email address is too long."
            !EMAIL_REGEX.matches(trimmed) -> "Please enter a valid email address."
            else -> null
        }
    }

    fun validateEmailLogin(email: String, password: String): String? {
        validateEmail(email)?.let { return it }
        if (password.isEmpty()) return "Please enter your password."
        if (password.length < 6) return "Password must be at least 6 characters."
        return null
    }

    fun validateEmailRegistration(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {
        val cleanName = fullName.trim()
        if (cleanName.length < 2) return "Full name must be at least 2 characters."
        if (cleanName.length > 80) return "Full name must be 80 characters or fewer."
        validateEmail(email)?.let { return it }
        if (password.length < 6) return "Password must be at least 6 characters."
        if (password.length > 128) return "Password must be 128 characters or fewer."
        if (password != confirmPassword) return "Passwords do not match."
        return null
    }

    fun friendlyFirebaseAuthError(error: Throwable): String {
        val authEx = error as? FirebaseAuthException
        val code = authEx?.errorCode.orEmpty()
        return when {
            error is FirebaseAuthWeakPasswordException || code == "ERROR_WEAK_PASSWORD" ->
                "Password is too weak. Use at least 6 characters."
            error is FirebaseAuthUserCollisionException || code == "ERROR_EMAIL_ALREADY_IN_USE" ->
                "An account with this email already exists. Try Login with Email or Google Sign-In."
            error is FirebaseAuthInvalidUserException || code == "ERROR_USER_NOT_FOUND" ->
                "No ArenaX24 account found for this email address."
            error is FirebaseAuthInvalidCredentialsException ||
                code == "ERROR_WRONG_PASSWORD" ||
                code == "ERROR_INVALID_CREDENTIAL" ->
                "Incorrect email or password. Check your credentials and try again."
            code == "ERROR_INVALID_EMAIL" ->
                "Please enter a valid email address."
            code == "ERROR_USER_DISABLED" ->
                "This account has been disabled. Contact Customer Support."
            code == "ERROR_OPERATION_NOT_ALLOWED" ||
                (error.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true) ||
                (error.message?.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) == true) ->
                "Email/Password authentication is not enabled in Firebase Console yet. Enable Email/Password under Authentication -> Sign-in method."
            code == "ERROR_TOO_MANY_REQUESTS" ->
                "Too many attempts. Please wait a moment and try again."
            error is FirebaseNetworkException || code == "ERROR_NETWORK_REQUEST_FAILED" ->
                "Network error. Check your internet connection and try again."
            else -> error.localizedMessage ?: "Authentication failed. Please try again."
        }
    }
}
