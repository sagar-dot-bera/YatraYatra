package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PasswordResetViewModel : ViewModel() {
    var userEmailMutable: MutableLiveData<String> = MutableLiveData()
    val userEmail: LiveData<String> = userEmailMutable
    private val firebaseAuth = Firebase.auth
    private var isMailValidMutable = MutableLiveData<Boolean>()
    val isMailValid: LiveData<Boolean> = isMailValidMutable
    private val validate = Validate()
    private val isPasswordSentMutable = MutableLiveData<Boolean>()
    private val isPasswordSent = isPasswordSentMutable
    private val TAG = "PasswordResetViewModel"
    init {
        isPasswordSentMutable.value = false
    }

    //function to send email to user
    suspend fun sendEmail(userEmail: String): Boolean{
        var isPasswordResetEmailSent = false

        try {
            firebaseAuth.sendPasswordResetEmail(userEmail).await()
            isPasswordResetEmailSent = true
        } catch (e: Exception) {
            Log.d("LoginWithEmailViewModel", "sendEmail: " + e.message)

        }
        return isPasswordResetEmailSent
    }

    fun validateAndSendEmail(){

         if(isMailValid.value == true){
             viewModelScope.launch {
                 Log.d(TAG, "validateAndSendEmail: email sent" + userEmail.value.toString())
                 isPasswordSentMutable.value = sendEmail(userEmail.value.toString())
             }
         }
    }

    fun setIsMailValid(){
        isMailValidMutable.value = validate.validateUserEmail(userEmail.value.toString())
    }

}