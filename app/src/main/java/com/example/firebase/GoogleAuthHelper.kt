package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.util.Patterns
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.PreferencesRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.app
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Konfigurasi Google Sign-In tidak ditemukan.")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context as? Activity ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Tipe kredensial tidak dikenali.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Gagal masuk dengan Google.")
        }
    }
}

fun onAppleSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context as? Activity
    if (activity == null) {
        onAuthError("Activity tidak tersedia untuk membuka login Apple.")
        return
    }

    val provider = OAuthProvider.newBuilder("apple.com")
        .setScopes(listOf("email", "name"))
        .addCustomParameter("locale", "id")
        .build()

    scope.launch {
        try {
            val pending = Firebase.auth.pendingAuthResult
            if (pending != null) {
                pending.await()
            } else {
                Firebase.auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthException) {
            val msg = e.message.orEmpty()
            val code = e.errorCode
            if (code.contains("CANCEL", ignoreCase = true) ||
                msg.contains("canceled", ignoreCase = true) ||
                msg.contains("cancelled", ignoreCase = true)
            ) {
                Log.w(TAG, "Apple Sign-In cancelled: $msg", e)
                onAuthCancelled()
            } else if (code == "ERROR_OPERATION_NOT_ALLOWED" ||
                msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
                msg.contains("disabled", ignoreCase = true)
            ) {
                Log.w(TAG, "Apple Sign-In not enabled in Firebase Console", e)
                onAuthError(
                    "Login Apple belum diaktifkan di Firebase Console (Authentication > Sign-in method > Apple). " +
                        "Aktifkan di Firebase Console atau lanjutkan dengan Google / Email sendiri!"
                )
            } else {
                Log.e(TAG, "Apple Sign-In failed ($code)", e)
                onAuthError(e.localizedMessage ?: "Gagal masuk dengan Apple.")
            }
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            if (msg.contains("canceled", ignoreCase = true) ||
                msg.contains("cancelled", ignoreCase = true)
            ) {
                Log.w(TAG, "Apple Sign-In cancelled: $msg", e)
                onAuthCancelled()
            } else {
                Log.e(TAG, "Apple Sign-In failed", e)
                onAuthError(e.localizedMessage ?: "Gagal masuk dengan Apple.")
            }
        }
    }
}

fun sendFirebaseEmailLoginLink(
    context: Context,
    rawEmail: String,
    prefsRepo: PreferencesRepository,
    onLinkSent: (String) -> Unit,
    onError: (message: String, providerDisabled: Boolean) -> Unit,
    scope: CoroutineScope
) {
    val cleanEmail = rawEmail.trim()
    if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
        onError("Masukkan alamat email yang valid ya! Contoh: shakilla@email.com", false)
        return
    }

    val projectId = try {
        Firebase.app.options.projectId?.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    } ?: "gen-lang-client-0103703191"

    val actionCodeSettings = ActionCodeSettings.newBuilder()
        .setUrl("https://$projectId.firebaseapp.com/emailSignIn")
        .setHandleCodeInApp(true)
        .setAndroidPackageName(context.packageName, true, null)
        .build()

    scope.launch {
        try {
            prefsRepo.setPendingEmailLinkAddress(cleanEmail)
            Firebase.auth.sendSignInLinkToEmail(cleanEmail, actionCodeSettings).await()
            onLinkSent(
                "Link login Firebase terkirim ke $cleanEmail! Buka email tersebut di HP ini lalu ketuk link-nya untuk masuk Cloud."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthException) {
            val code = e.errorCode
            val msg = e.message.orEmpty()
            val disabled = code == "ERROR_OPERATION_NOT_ALLOWED" ||
                msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
                msg.contains("disabled", ignoreCase = true) ||
                msg.contains("ADMIN_ONLY_OPERATION", ignoreCase = true)
            Log.w(TAG, "Email link send failed ($code)", e)
            val humanMessage = if (disabled) {
                "Email Link Firebase belum diaktifkan di Firebase Console (Authentication > Sign-in method > Email/Password > Email link). " +
                    "Kamu tetap bisa pakai 'Masuk Langsung dengan Email Ini' di bawah!"
            } else {
                e.localizedMessage ?: "Gagal mengirim link login ke email."
            }
            onError(humanMessage, disabled)
        } catch (e: Exception) {
            Log.e(TAG, "Email link send failed", e)
            onError(e.localizedMessage ?: "Gagal mengirim link login ke email.", false)
        }
    }
}

suspend fun handleEmailLinkIntentIfPresent(
    intent: Intent?,
    prefsRepo: PreferencesRepository
): String? {
    val link = intent?.data?.toString() ?: return null
    val auth = try {
        Firebase.auth
    } catch (_: Exception) {
        return null
    }
    if (!auth.isSignInWithEmailLink(link)) return null
    val pendingEmail = prefsRepo.pendingEmailLinkAddress.first().trim()
    if (pendingEmail.isBlank()) return null

    return try {
        auth.signInWithEmailLink(pendingEmail, link).await()
        prefsRepo.setPendingEmailLinkAddress("")
        "Berhasil login dengan email $pendingEmail! ✉️☁️"
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to complete signInWithEmailLink", e)
        null
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
