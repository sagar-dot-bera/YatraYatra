package com.example.yatrayatra.model

import com.example.yatrayatra.Validate

data class User(
    var firstName: String = "",
    var lastName: String = "",
    var userId: String = "",
    var userEmail: String = "",
    var userPassword: String = "",
    var userProfileImage: String = ""
) {

    companion object {
        fun isValid(user: User): Boolean {
            val validate = Validate()
            val isPasswordValid = validate.checkPasswordContainDigit(user.userPassword) &&
                    validate.checkPasswordContainLowerCase(user.userPassword) &&
                    validate.checkPasswordContainsUpperCase(user.userPassword)

            val isFirstNameValid = validate.checkOnlyLetters(user.firstName)
            val isLastNameValid = validate.checkOnlyLetters(user.lastName)

            val isEmailValid = validate.validateUserEmail(user.userEmail)

            return isPasswordValid && isEmailValid && isFirstNameValid && isLastNameValid
        }

        fun isEmailAndPasswordValid(user: User): Boolean {
            val validate = Validate()
            val isPasswordValid = validate.checkPasswordContainDigit(user.userPassword) &&
                    validate.checkPasswordContainLowerCase(user.userPassword) &&
                    validate.checkPasswordContainsUpperCase(user.userPassword)
            val isEmailValid = validate.validateUserEmail(user.userEmail)

            return isPasswordValid && isEmailValid
        }
    }
}
