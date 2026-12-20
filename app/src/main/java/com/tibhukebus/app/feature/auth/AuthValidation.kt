package com.tibhukebus.app.feature.auth


/** What is wrong with a form field. The screen turns it into a message in the user's language. */
enum class FieldError { Required, InvalidEmail, PasswordTooShort, PasswordMismatch, InvalidPhone }

/** Form rules, kept free of Android classes so they can be unit tested. */
object AuthValidation {
    const val MIN_PASSWORD_LENGTH = 6

    private val emailPattern = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val phonePattern = Regex("^\\+?[0-9 ]{9,15}$")

    fun required(value: String): FieldError? =
        if (value.isBlank()) FieldError.Required else null

    fun email(value: String): FieldError? = when {
        value.isBlank() -> FieldError.Required
        !emailPattern.matches(value.trim()) -> FieldError.InvalidEmail
        else -> null
    }

    fun password(value: String): FieldError? = when {
        value.isEmpty() -> FieldError.Required
        value.length < MIN_PASSWORD_LENGTH -> FieldError.PasswordTooShort
        else -> null
    }

    fun confirmPassword(password: String, confirmation: String): FieldError? = when {
        confirmation.isEmpty() -> FieldError.Required
        confirmation != password -> FieldError.PasswordMismatch
        else -> null
    }

    /** The phone number is optional; when given it must look like one. */
    fun phone(value: String): FieldError? =
        if (value.isBlank() || phonePattern.matches(value.trim())) null else FieldError.InvalidPhone
}
