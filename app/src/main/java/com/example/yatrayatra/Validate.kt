package com.example.yatrayatra

class Validate {

    fun validateUserName(userName: String): Boolean {
        val userNamePattern = Regex("[a-zA-Z]+")

        return userNamePattern.matches(userName)

    }

    fun validateUserEmail(userEmail: String): Boolean {
        val userEmailPattern =
            Regex("^[a-zA-Z0-9_*%+]+@[a-zA-Z]+\\.[a-zA-Z]{3,}$", RegexOption.IGNORE_CASE)
        return userEmailPattern.matches(userEmail)
    }


    fun checkPasswordContainDigit(userPassword: String): Boolean {
        val checkDigitPassword = Regex("^(?=.*\\d).+$")
        return checkDigitPassword.matches(userPassword)
    }

    fun checkPasswordContainLowerCase(userPassword: String): Boolean {
        val checkLowerCasePassword = Regex("^(?=.*[a-z]).+$")
        return checkLowerCasePassword.matches(userPassword)
    }

    fun checkPasswordContainsUpperCase(userPassword: String): Boolean{
        val checkUpperCasePassword = Regex("^(?=.*[A-Z]).+$")
        return checkUpperCasePassword.matches(userPassword)
    }

    fun checkPhoneNumber(userPhone: String): Boolean{
        val checkPhoneNumberRegex = Regex("^[0-9]{10}")

        return checkPhoneNumberRegex.matches(userPhone)
    }

    fun checkOnlyLetters(checkString: String): Boolean{
        val checkStringRegex = Regex("[a-zA-Z]+")

        return checkStringRegex.matches(checkString)
    }


}