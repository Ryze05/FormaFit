package com.example.proyecto_multimedia.utils

fun isValidEmail(email: String) = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

fun isValidPassword(password: String) = password.length >= 6

fun isValidUsername(username: String) = username.isNotBlank()

fun samePasswords(password1: String, password2: String) = password1 == password2