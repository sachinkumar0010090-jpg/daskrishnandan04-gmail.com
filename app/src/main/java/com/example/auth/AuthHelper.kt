package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.Base64

private const val TAG = "AuthHelper"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val auth = Firebase.auth
    val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    trySend(auth.currentUser)
    awaitClose { auth.removeAuthStateListener(listener) }
}

private fun generateNonce(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
}

suspend fun attemptAutoSignIn(context: Context): Result<Unit> {
    if (Firebase.auth.currentUser != null) return Result.success(Unit)
    val activity = context.findActivity() ?: return Result.success(Unit)
    val webClientId = context.getString(R.string.default_web_client_id)
    val credentialManager = CredentialManager.create(context)

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(webClientId)
        .setAutoSelectEnabled(true)
        .setNonce(generateNonce())
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return try {
        val result = credentialManager.getCredential(request = request, context = activity)
        handleGoogleCredential(result)
    } catch (e: CancellationException) {
        throw e
    } catch (e: NoCredentialException) {
        Log.d(TAG, "No authorized Google account available for silent sign-in.")
        Result.success(Unit)
    } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "Silent sign-in cancelled.", e)
        Result.success(Unit)
    } catch (e: GetCredentialException) {
        Log.w(TAG, "Silent sign-in unavailable: ${e.message}")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.w(TAG, "Unexpected error during silent sign-in", e)
        Result.success(Unit)
    }
}

suspend fun signInWithGoogle(context: Context): Result<Unit> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Unable to open sign-in screen from current context."))
    val webClientId = context.getString(R.string.default_web_client_id)
    val credentialManager = CredentialManager.create(context)

    val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
        .setNonce(generateNonce())
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    return try {
        val result = credentialManager.getCredential(request = request, context = activity)
        handleGoogleCredential(result)
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "Google sign-in cancelled by user.", e)
        Result.failure(SignInCancelledException())
    } catch (e: NoCredentialException) {
        Log.w(TAG, "No Google account found on device.", e)
        Result.failure(IllegalStateException("No Google account found. Please add a Google account on this device."))
    } catch (e: GetCredentialException) {
        Log.e(TAG, "Google sign-in credential error", e)
        Result.failure(IllegalStateException("Sign-in could not be completed. Please try again."))
    } catch (e: Exception) {
        Log.e(TAG, "Unexpected Google sign-in error", e)
        Result.failure(IllegalStateException(e.localizedMessage ?: "Sign-in failed."))
    }
}

class SignInCancelledException : Exception("Sign-in cancelled")

private suspend fun handleGoogleCredential(result: GetCredentialResponse): Result<Unit> {
    val credential = result.credential
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        return try {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Invalid Google ID token received", e)
            Result.failure(IllegalStateException("Invalid sign-in token received. Please try again."))
        } catch (e: Exception) {
            Log.e(TAG, "Firebase credential exchange failed", e)
            Result.failure(IllegalStateException("Could not verify your Google account with the portal."))
        }
    }
    return Result.failure(IllegalStateException("Unsupported sign-in credential returned."))
}

suspend fun signOutUser(context: Context) {
    withContext(NonCancellable + Dispatchers.IO) {
        try {
            Firebase.auth.signOut()
        } catch (e: Exception) {
            Log.w(TAG, "Firebase signOut warning", e)
        }
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
            Log.w(TAG, "Credential state clear warning", e)
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected clearCredentialState error", e)
        }
    }
}
