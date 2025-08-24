package com.example.composelearning.models

import android.app.Activity
import android.content.Intent
import com.example.composelearning.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class GoogleSignInHelper(
    private val activity: Activity,
    private val onSignSuccess: (String) -> Unit,
    private val onSignFailure: (Exception) -> Unit
) {
        private val googleSignInClient: GoogleSignInClient by lazy {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(activity.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()

            GoogleSignIn.getClient(activity, gso)
        }

        fun signIn() {
            val signInIntent = googleSignInClient.signInIntent
            activity.startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN)
        }

        fun handleSignInResult(data: Intent?) {
            try {
                val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                val account = task.getResult(ApiException::class.java)
                if (account != null) {
                    account.idToken?.let { idToken -> onSignSuccess(idToken) }
                } else {
                    onSignFailure(Exception("Google Sign-In failed"))
                }
                account.idToken?.let { onSignSuccess(it) }
            } catch (e: Exception) {
                onSignFailure(e)
            }
        }



    companion object {
            const val RC_GOOGLE_SIGN_IN = 9001
        }
}

