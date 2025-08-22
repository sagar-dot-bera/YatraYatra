package com.example.yatrayatra.repository

import android.util.Log
import com.example.yatrayatra.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class UserAuthenticationRepository {
    private var firebaseAuth = Firebase.auth
    private val db = Firebase.firestore
    val TAG = "UserAuthenticationRepository"

    suspend fun createNewUser(user: User): Boolean {
        return try {
            var userCreatedStatus = false
            val authStatus =
                firebaseAuth.createUserWithEmailAndPassword(user.userEmail, user.userPassword)
                    .await()

            if (authStatus.user != null) {
                Log.d(TAG, "createNewUser: User Created")
                val firebaseUser = firebaseAuth.currentUser

                userCreatedStatus = true
                Log.d(TAG,"user Create status $userCreatedStatus")
                addUserToDb(user)
            }

            userCreatedStatus
        } catch (ex: Exception) {
            false
        }
    }

    suspend fun sendVerificationEmail(): Boolean {
        val currentUser = firebaseAuth.currentUser //get current user
        var isSent = false //status of email sent


        try {
            currentUser!!.sendEmailVerification().await()
            isSent = true
            Log.d(TAG, "sendVerificationEmail: Email sent")
            FirebaseAuth.getInstance().signOut() //sign out user
        } catch (e: Exception) {
            Log.d(TAG, "sendVerificationEmail: Email not sent")

        }
        return isSent

    }

    suspend fun loginExitingUser(user: User): Boolean {
        return try {
            firebaseAuth.signInWithEmailAndPassword(user.userEmail.trim(), user.userPassword.trim())
                .await()
            Log.d(TAG, "loginExitingUser: Login Successful")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d(TAG, "loginExitingUser: Login Failed")
            false
        }
    }

    //added user data to the db from google one tap
    suspend fun addGoogleOneTapUserToDb(user: User): Boolean {
        var userCreatedStatus = false

        db.collection("users").document(user.userEmail).set(user)
            .addOnSuccessListener {
                Log.d(TAG, "createNewUser: User added to db")
                userCreatedStatus = true
            }

        Log.d(TAG, "createNewUser: User Created Status: " + userCreatedStatus)

        return true
    }

    private suspend fun addUserToDb(user: User) {
        db.collection("users").document(user.userEmail).set(user)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    Log.d(TAG, "createNewUser: User added to db")

                } else {
                    Log.d(TAG, "createNewUser: User not added to db")
                }
            }.await()

    }

}