package com.example.yatrayatra

import android.app.Activity
import android.util.Log
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.User
import com.example.yatrayatra.repository.UserAuthenticationRepository
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class LoginSubViewModel : ViewModel() {
    // TODO: Implement the ViewModel
    private var _userEmail = MutableLiveData<String>()
    val userEmail = _userEmail
    val userAuthenticationRepository = UserAuthenticationRepository()
    private val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }
    private val TAG = "LoginSubViewModel"

    //method to sing in user using google id token
    suspend fun  beginSingIn(activity: Activity): Boolean {
        Log.d(TAG, "beginSingIn called")
        var isLoginComplete = false
        val credentialManager = androidx.credentials.CredentialManager.create(activity) //reference to credential manager

        //create request to get google id token
        val signInOptions: GetSignInWithGoogleOption =
            GetSignInWithGoogleOption.Builder(activity.getString(R.string.web_client_id))
                .build()

        //build request to get google id token
        Log.d(TAG, "request created")
        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(signInOptions)
            .build()
        Log.d(TAG, "request built")

            Log.d(TAG, "launch called")
            try {
                //get result from credential manager
                val result = credentialManager.getCredential(activity, request)
                Log.d(TAG, "result obtained")
                //handle result
                isLoginComplete = handelSignInResult(result)
                Log.d(TAG, "result handled login status $isLoginComplete")
            } catch (ex: Exception) {
                ex.printStackTrace()
                Log.d(TAG, "Exception caught ${ex.message}")
            }
        return isLoginComplete
    }

    //if method to handel user sing in result
    private suspend  fun handelSignInResult(request: GetCredentialResponse): Boolean {
        Log.d(TAG, "handelSignInResult called")
        when (val credential = request.credential) {
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    Log.d(TAG, "google id token credential received")
                    //method to get google id token
                    val googleIdTokenCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)
                    val googleTokenId = googleIdTokenCredential.idToken
                    Log.d(TAG, "google id token obtained $googleTokenId")
                    val firebaseCredential = GoogleAuthProvider.getCredential(googleTokenId, null)

                    val authResult = auth.signInWithCredential(firebaseCredential).await()
                    Log.d(TAG, "auth result $authResult")

                    //adding user to firebase database
                    if(authResult.user != null){
                            userAuthenticationRepository.addGoogleOneTapUserToDb(
                                User(
                                    userEmail = googleIdTokenCredential.id,
                                    lastName = googleIdTokenCredential.familyName!!,
                                    firstName = googleIdTokenCredential.givenName!!,
                                    userId = googleIdTokenCredential.id,
                                    userProfileImage = googleIdTokenCredential.profilePictureUri.toString()
                                )
                            )
                        Log.d(TAG,"new user added to db")
                        return true
                    }

                }
            }
        }
        return  false
    }


}