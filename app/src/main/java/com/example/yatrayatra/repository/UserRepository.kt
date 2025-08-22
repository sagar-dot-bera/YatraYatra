package com.example.yatrayatra.repository

import android.net.Uri
import android.util.Log
import com.example.yatrayatra.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await

class UserRepository {
    val currentUser = Firebase.auth.currentUser
    val userdb = Firebase.firestore
    private val TAG = "UserRepository"


    suspend fun fetchUserInformation(): User? {
        return try {
            val currentUser = Firebase.auth.currentUser
            Log.d(TAG,"fetch user first and last name invoked")
            val userDoc = userdb.collection("users").document(currentUser?.email!!).get().await()
            userDoc.toObject(User::class.java)
        } catch (ex: Exception) {
            Log.d(TAG,"fetch user first and last name failed")
            ex.printStackTrace()
            null
        }
    }


    suspend fun uploadUserProfileImage(imageUri: Uri): Boolean{
        return try {
            imageUri.let { snapshot ->
                val storage = Firebase.storage

                val profilePicRef = storage.reference.child("ProfilePictures/${currentUser?.email}.jpg")

                profilePicRef.putFile(snapshot).addOnSuccessListener {
                    Log.d(TAG,"upload user profile image success")

                    profilePicRef.downloadUrl.addOnSuccessListener {
                        Log.d(TAG,"upload user profile image success")
                        userdb.collection("users").document(currentUser?.email!!).update("userProfileImage",it.toString())
                    }
                }.addOnFailureListener{
                    Log.d(TAG,"upload user profile image failed")
                    it.printStackTrace()
                }.await()
            }
            true
        } catch (ex: Exception){
            false
        }
    }








}