package com.example.yatrayatra

import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.repository.UserRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    var _firstName = MutableLiveData<String>()
    var _lastName = MutableLiveData<String>()
    val firstName: MutableLiveData<String> = _firstName
    val lastName: MutableLiveData<String> = _lastName
    val TAG = "ProfileViewModel"
    //holding current user first name and last name
    val currentFirstName = MutableLiveData<String>()
    val currentLastName = MutableLiveData<String>()
    val userRepository = UserRepository()

    var _isProfilePictureUpdated = MutableLiveData<Boolean>()
    var _isFirstNameUpdated = MutableLiveData<Boolean>()
    var _isLastNameUpdated = MutableLiveData<Boolean>()

    val isProfilePictureUpdated: MutableLiveData<Boolean> = _isProfilePictureUpdated
    val isFirstNameUpdated: MutableLiveData<Boolean> = _isFirstNameUpdated
    val isLastNameUpdated: MutableLiveData<Boolean> = _isLastNameUpdated

    init {
        _firstName.value = "First Name"
        _lastName.value = "Last Name"
        _isProfilePictureUpdated.value = false
        _isFirstNameUpdated.value = false
        _isLastNameUpdated.value = false

    }

    private val userdb = Firebase.firestore
    val currentUser = Firebase.auth.currentUser


    fun setUserFirstAndLastName() {
        viewModelScope.launch {
            val user = userRepository.fetchUserInformation()
            Log.d("ProfileViewModel", "${user?.firstName} ${user?.lastName}")
            _firstName.postValue(user?.firstName)
            _lastName.postValue(user?.lastName)
            //setting current user name to use for matching with new user name
            currentLastName.postValue(user?.lastName)
            currentLastName.postValue(user?.firstName)
        }
    }


    //method to update first name
    fun updateFirstName(firstName: String) {
        if (currentUser != null) {
            //update user first name with new first name
            userdb.collection("users").document(currentUser.email!!).update("firstName", firstName)
        }
    }

    //method to update user last name
    fun updateLastName(lastName: String) {
        //check if current user is signed in
        if (currentUser != null) {
            //update user last name with new last name
            userdb.collection("users").document(currentUser.email!!).update("lastName", lastName)
        }
    }

    suspend fun updateProfilePicture(uri: Uri): Boolean {
        return try {
            val result = userRepository.uploadUserProfileImage(uri)
            Log.d(TAG, "updateProfilePicture: $result")

            result
        } catch (ex: Exception) {
            Log.d(TAG, "updateProfilePicture: ${ex.message}")
            return false
        }
    }

    fun setProfilePictureUpdated(status: Boolean){
        _isProfilePictureUpdated.value = status
    }

    fun setFirstNameUpdated(status: Boolean){
        _isFirstNameUpdated.value = status
    }

    fun setLastNameUpdated(status: Boolean){
        _isLastNameUpdated.value = status
    }

    suspend fun getNewProfileImage(): String {
        return try {
            val user = userRepository.fetchUserInformation()
            user!!.userProfileImage
        }catch (e: Exception){
            Log.d(TAG, "getNewProfileImage: ${e.message}")
            return ""
        }
    }

}