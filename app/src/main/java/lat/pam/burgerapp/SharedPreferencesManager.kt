package lat.pam.burgerapp

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)

    companion object {
        // Auth Keys
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"

        // Additional Keys
        private const val KEY_PHONE_NUMBER = "phoneNumber"
        private const val KEY_PROFILE_PICTURE_URL = "profilePictureUrl"
        private const val KEY_BIO = "bio"
        private const val KEY_DATE_OF_BIRTH = "dateOfBirth"
        private const val KEY_GENDER = "gender"

        // Session Keys
        private const val KEY_LAST_LOGIN = "lastLogin"
        private const val KEY_LOGIN_COUNT = "loginCount"
        private const val KEY_FIRST_TIME_USER = "firstTimeUser"
    }

    // ========================================
    // AUTH FUNCTIONS
    // ========================================

    // Registrasi user baru (Sign Up)
    fun registerUser(username: String, email: String, password: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USERNAME, username.trim())
            putString(KEY_EMAIL, email.trim())
            putString(KEY_PASSWORD, password.trim())
            putLong(KEY_LAST_LOGIN, System.currentTimeMillis())
            putInt(KEY_LOGIN_COUNT, 1)
            putBoolean(KEY_FIRST_TIME_USER, true)
            apply()
        }
    }

    // Login user
    fun login() {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putLong(KEY_LAST_LOGIN, System.currentTimeMillis())
            putInt(KEY_LOGIN_COUNT, getLoginCount() + 1)
            apply()
        }
    }

    // Logout user (data tetap tersimpan)
    fun logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }

    // Clear all data (hapus akun)
    fun clearAllData() {
        prefs.edit().clear().apply()
    }

    // ========================================
    // CHECK FUNCTIONS
    // ========================================

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    fun isUserRegistered(): Boolean = getEmail().isNotEmpty()

    // ========================================
    // USER DATA GETTERS
    // ========================================

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "")?.trim() ?: ""
    fun getEmail(): String = prefs.getString(KEY_EMAIL, "")?.trim() ?: ""
    fun getPassword(): String = prefs.getString(KEY_PASSWORD, "")?.trim() ?: ""
    fun getPhoneNumber(): String = prefs.getString(KEY_PHONE_NUMBER, "")?.trim() ?: ""
    fun getBio(): String = prefs.getString(KEY_BIO, "")?.trim() ?: ""
    fun getDateOfBirth(): String = prefs.getString(KEY_DATE_OF_BIRTH, "")?.trim() ?: ""
    fun getGender(): String = prefs.getString(KEY_GENDER, "")?.trim() ?: ""

    // ========================================
    // USER DATA SETTERS
    // ========================================

    fun setUsername(username: String) {
        prefs.edit().putString(KEY_USERNAME, username.trim()).apply()
    }

    fun setEmail(email: String) {
        prefs.edit().putString(KEY_EMAIL, email.trim()).apply()
    }

    fun setPassword(password: String) {
        prefs.edit().putString(KEY_PASSWORD, password.trim()).apply()
    }

    fun setPhoneNumber(phone: String) {
        prefs.edit().putString(KEY_PHONE_NUMBER, phone.trim()).apply()
    }

    fun setBio(bio: String) {
        prefs.edit().putString(KEY_BIO, bio.trim()).apply()
    }

    fun setDateOfBirth(date: String) {
        prefs.edit().putString(KEY_DATE_OF_BIRTH, date.trim()).apply()
    }

    fun setGender(gender: String) {
        prefs.edit().putString(KEY_GENDER, gender.trim()).apply()
    }

    // ========================================
    // UPDATE PROFILE
    // ========================================

    fun updateProfile(
        username: String? = null,
        email: String? = null,
        phone: String? = null,
        bio: String? = null,
        dateOfBirth: String? = null,
        gender: String? = null
    ) {
        prefs.edit().apply {
            username?.let { putString(KEY_USERNAME, it.trim()) }
            email?.let { putString(KEY_EMAIL, it.trim()) }
            phone?.let { putString(KEY_PHONE_NUMBER, it.trim()) }
            bio?.let { putString(KEY_BIO, it.trim()) }
            dateOfBirth?.let { putString(KEY_DATE_OF_BIRTH, it.trim()) }
            gender?.let { putString(KEY_GENDER, it.trim()) }
            apply()
        }
    }

    // ========================================
    // SESSION FUNCTIONS
    // ========================================

    fun getLastLoginTime(): Long = prefs.getLong(KEY_LAST_LOGIN, 0L)

    fun getLastLoginFormatted(): String {
        val time = getLastLoginTime()
        if (time == 0L) return "Belum pernah login"

        val now = System.currentTimeMillis()
        val diff = now - time
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            days > 0 -> "$days hari yang lalu"
            hours > 0 -> "$hours jam yang lalu"
            minutes > 0 -> "$minutes menit yang lalu"
            else -> "Baru saja"
        }
    }

    fun getLoginCount(): Int = prefs.getInt(KEY_LOGIN_COUNT, 0)

    fun isFirstTimeUser(): Boolean = prefs.getBoolean(KEY_FIRST_TIME_USER, true)

    fun setFirstTimeUser(isFirstTime: Boolean) {
        prefs.edit().putBoolean(KEY_FIRST_TIME_USER, isFirstTime).apply()
    }

    // ========================================
    // UTILITY FUNCTIONS
    // ========================================

    fun isProfileComplete(): Boolean {
        return getUsername().isNotEmpty() &&
                getEmail().isNotEmpty() &&
                getPhoneNumber().isNotEmpty() &&
                getDateOfBirth().isNotEmpty() &&
                getGender().isNotEmpty()
    }
}