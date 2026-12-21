package id.ac.umy.umyfind.util

/**
 * Form validation rules (AUTH-2). They match the server's rules so the user
 * sees the error under the field before anything is sent.
 * Pure Kotlin with no Android classes, so they can be unit tested.
 * Each function returns an error message, or null when the value is valid.
 */
object Validators {
    private val EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val NIM = Regex("^\\d{8,15}$")
    private val PHONE = Regex("^\\+?\\d{9,15}$")

    fun fullName(value: String): String? = when {
        value.isBlank() -> "Full name is required"
        value.trim().length > 100 -> "Full name is too long"
        else -> null
    }

    fun nim(value: String): String? = when {
        value.isBlank() -> "NIM is required"
        !NIM.matches(value.trim()) -> "NIM must contain 8 to 15 digits"
        else -> null
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email is required"
        !EMAIL.matches(value.trim()) -> "Email format is not valid"
        else -> null
    }

    /** Phone is optional. */
    fun phone(value: String): String? = when {
        value.isBlank() -> null
        !PHONE.matches(value.trim()) -> "Phone number is not valid"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Password is required"
        value.length < 8 -> "Password must be at least 8 characters"
        !value.any { it.isLetter() } || !value.any { it.isDigit() } -> "Password must contain letters and numbers"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Please confirm your password"
        confirm != password -> "Passwords do not match"
        else -> null
    }

    fun required(value: String, label: String): String? =
        if (value.isBlank()) "$label is required" else null

    /** CLM-3: proof of ownership, 20 to 500 characters. */
    fun proof(value: String): String? = when {
        value.trim().length < 20 -> "Describe your proof in at least 20 characters"
        value.trim().length > 500 -> "Proof can be at most 500 characters"
        else -> null
    }

    /** CLM-3: the contact phone is required on a claim. */
    fun requiredPhone(value: String): String? =
        if (value.isBlank()) "Phone number is required" else phone(value)

    /** CLM-8: a note is required when rejecting. */
    fun rejectNote(value: String): String? = when {
        value.isBlank() -> "Write why the claim is rejected"
        value.trim().length > 255 -> "Note can be at most 255 characters"
        else -> null
    }
}
