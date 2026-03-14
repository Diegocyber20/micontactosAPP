package com.example.micontactosapp.util

import android.util.Patterns

object Validator {
    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPhone(phone: String): Boolean {
        // Simple phone validation: at least 7 digits
        return phone.isNotEmpty() && phone.length >= 7 && phone.all { it.isDigit() || it == '+' || it == '-' || it == ' ' }
    }
}
