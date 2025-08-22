package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.model.User
import com.example.yatrayatra.repository.UserAuthenticationRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LoginWithEmailViewModel : ViewModel() {
    val firebaseAuth = Firebase.auth
    var user: MutableLiveData<User> = MutableLiveData<User>(User())
    var _isValid = MutableLiveData<Boolean>()
    val isValid: LiveData<Boolean> = _isValid
    val validate = Validate()
    private val userAuthRepository = UserAuthenticationRepository()


    init {
        _isValid.value = false
        Log.d("LoginWithEmailViewModel", "init: " + isValid.value)
    }

    private fun validateUserData(user: User) {
        _isValid.value = User.isEmailAndPasswordValid(user)
    }


    suspend fun loginUser(user: User): Boolean{
        return try {
            val statusOfLogin   = userAuthRepository.loginExitingUser(user)
            statusOfLogin
        } catch (ex: Exception){
            false
        }
    }




}