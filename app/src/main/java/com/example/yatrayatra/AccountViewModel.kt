package com.example.yatrayatra

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.User
import com.example.yatrayatra.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AccountViewModel : ViewModel() {
    val auth = FirebaseAuth.getInstance()

    var isUserSignedIn: MutableLiveData<Boolean> = MutableLiveData<Boolean>()
    val _isUserSingedIn: LiveData<Boolean> = isUserSignedIn //to store user singed in status
    val userRepository = UserRepository()
    val _user: MutableLiveData<User> = MutableLiveData<User>() //to store user details
    val user: LiveData<User> = _user

    //method to fetch user details from database
    suspend fun getNewProfileImage() {
        try {
            val userTemp = userRepository.fetchUserInformation()

            withContext(Dispatchers.Main){
                userTemp.let {
                    _user.value = it
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

}