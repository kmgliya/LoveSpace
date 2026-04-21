package com.example.love.data.di

import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Логирование критических действий и ошибок в Crashlytics без персональных данных.
 */
object AppLogger {

    private val crashlytics: FirebaseCrashlytics
        get() = FirebaseCrashlytics.getInstance()

    fun logLoginSuccess() {
        crashlytics.log("auth_login_success")
    }

    fun logLoginError(errorCode: String?) {
        crashlytics.setCustomKey("last_login_error", errorCode ?: "unknown")
        crashlytics.log("auth_login_error")
    }

    fun logSignOut() {
        crashlytics.log("auth_sign_out")
    }

    fun logCreateCoupleSuccess() {
        crashlytics.log("couple_create_success")
    }

    fun logCreateCoupleError(errorCode: String?) {
        crashlytics.setCustomKey("last_couple_error", errorCode ?: "unknown")
        crashlytics.log("couple_create_error")
    }

    fun logJoinCoupleSuccess() {
        crashlytics.log("couple_join_success")
    }

    fun logJoinCoupleError(errorCode: String?) {
        crashlytics.setCustomKey("last_couple_error", errorCode ?: "unknown")
        crashlytics.log("couple_join_error")
    }

    fun logApiError(operation: String, throwable: Throwable?) {
        crashlytics.setCustomKey("api_operation", operation)
        throwable?.let { crashlytics.recordException(it) }
        crashlytics.log("api_error_$operation")
    }
}
