package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.model.User
import com.example.yatrayatra.repository.UserAuthenticationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignUpViewModel : ViewModel() {
    val validate = Validate()
    var user: MutableLiveData<User> = MutableLiveData<User>(User())
    var _isPasswordValid: MutableLiveData<Boolean> = MutableLiveData()
    var _isEmailValid: MutableLiveData<Boolean> = MutableLiveData()
    var _isValid: MutableLiveData<Boolean> = MutableLiveData()
    var _passwordContainsDigit: MutableLiveData<Boolean> = MutableLiveData()
    var _passwordContainsUpper: MutableLiveData<Boolean> = MutableLiveData()
    var _passwordContainsLower: MutableLiveData<Boolean> = MutableLiveData()
    val passwordContainsDigit: LiveData<Boolean> = _passwordContainsDigit
    val passwordContainsUpper: LiveData<Boolean> = _passwordContainsUpper
    val passwordContainsLower: LiveData<Boolean> = _passwordContainsLower
    var _firstName = MutableLiveData<Boolean>()
    val firstName: LiveData<Boolean> = _firstName
    var fistName: LiveData<Boolean> = firstName
    var _password = MutableLiveData<String>()
    var password: LiveData<String> = _password
    val _lastName = MutableLiveData<Boolean>()
    var lastName: LiveData<Boolean> = _lastName
    val isValid: LiveData<Boolean> = _isValid
    val userAuthRepository = UserAuthenticationRepository()


    init {
        _isValid.value = false
    }


    fun validateUserData(user: User) {
            Log.d("SignUpViewModel", "validateUserData: called")
            user.userPassword =
                password.value ?: throw IllegalArgumentException("User password is null")
            Log.d("validateUserData", "password ${password.value}")
            _isEmailValid.value = validate.validateUserEmail(user.userEmail);

            Log.d("validateData", "email ${_isEmailValid.value}")
            Log.d("validateData", "email ${validate.validateUserEmail(user.userEmail)}")
            _passwordContainsDigit.value = validate.checkPasswordContainDigit(user.userPassword)
            Log.d("validateData", "password contain digit ${_passwordContainsDigit.value}")
            _passwordContainsUpper.value = validate.checkPasswordContainsUpperCase(user.userPassword)
            Log.d("validateData", "password contain upper ${_passwordContainsUpper.value}")
            _passwordContainsLower.value = validate.checkPasswordContainLowerCase(user.userPassword)
            Log.d("validateData", "password contain lower ${_passwordContainsLower.value}")
            val passwordValidTemp =
                _passwordContainsDigit.value!! && _passwordContainsUpper.value!! && _passwordContainsLower.value!!
            _isPasswordValid.value = passwordValidTemp

            _firstName.value = validate.checkOnlyLetters(user.firstName.trim())
            _lastName.value = validate.checkOnlyLetters(user.lastName.trim())

            Log.d("SignUpViewModel", "validateUserData: UserPassword " + _isPasswordValid.value)
            Log.d("SignUpViewModel", "validateUserData: UserEmail" + _isEmailValid.value)

            _isValid.value = _isPasswordValid.value!! && _isEmailValid.value!!
            Log.d("SignUpViewModel", "validateUserData: " + _isValid.value)

    }

    suspend fun signUpUser(user: User): Boolean {
        return try {
            // Validate user data
            Log.d("createUser", "User password value ${password.value}")
            withContext(Dispatchers.Main) {validateUserData(user)}

            // Ensure that the password is set before proceeding

            val password =
                password.value ?: throw IllegalArgumentException("Password cannot be null")
            user.userPassword = password


            // Check if user data is valid
            if (_isValid.value == true) {
                // Attempt to create the new user
                val isUserCreated = userAuthRepository.createNewUser(user)
                Log.d("SignUpViewModel", "User created: $isUserCreated")
                isUserCreated
            } else {
                Log.d("SignUpViewModel", "User data is invalid.")
                false
            }
        } catch (ex: Exception) {
            Log.e("SignUpViewModel", "Error signing up user", ex)
            false
        }
    }

    //method to check weather password contain digit
    fun checkPasswordContainDigit(password: String): Boolean {
        return validate.checkPasswordContainDigit(password)

    }

    //method to check weather password contain upper case
    fun checkPasswordContainsUpperCase(password: String): Boolean {
        return validate.checkPasswordContainsUpperCase(password)
    }

    fun checkPasswordContainLowerCase(password: String): Boolean {
        return validate.checkPasswordContainLowerCase(password)
    }



}