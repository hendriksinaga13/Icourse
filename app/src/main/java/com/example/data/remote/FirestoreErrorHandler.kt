package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun logError(error: Throwable, operationType: OperationType, path: String?) {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        val providerArray = JSONArray().apply {
            user?.providerData?.forEach { info ->
                put(
                    JSONObject().apply {
                        put("providerId", info.providerId)
                        put("displayName", info.displayName)
                        put("email", info.email)
                    }
                )
            }
        }
        val authJson = JSONObject().apply {
            put("userId", user?.uid)
            put("email", user?.email)
            put("emailVerified", user?.isEmailVerified)
            put("isAnonymous", user?.isAnonymous)
            put("providerInfo", providerArray)
        }
        val payload = JSONObject().apply {
            put("error", error.message ?: error.javaClass.simpleName)
            put("operationType", operationType.value)
            put("path", path)
            put("authInfo", authJson)
        }
        Log.e(TAG, "Firestore Error: $payload", error)
    }

    fun isPermissionFailure(error: Throwable): Boolean {
        val code = (error as? FirebaseFirestoreException)?.code
        return code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            code == FirebaseFirestoreException.Code.UNAUTHENTICATED
    }

    fun friendlyMessage(error: Throwable): String {
        val code = (error as? FirebaseFirestoreException)?.code
        return when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Akses ditolak oleh aturan keamanan data. Pastikan Anda masuk dengan akun Google yang benar."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Sesi login berakhir. Silakan masuk kembali dengan akun Google Anda."
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                "Koneksi ke server iCourse sedang lambat. Periksa internet Anda lalu coba lagi."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Data yang diminta tidak ditemukan."
            else -> error.message?.takeIf { it.isNotBlank() }
                ?: "Terjadi kendala saat menyinkronkan data iCourse."
        }
    }
}
