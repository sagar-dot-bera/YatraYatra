package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.BillingDetail
import com.example.yatrayatra.model.FlightBook
import com.example.yatrayatra.model.FlightSearch
import com.example.yatrayatra.model.PaymentDetail
import com.example.yatrayatra.repository.FlightBookingRepository
import org.json.JSONObject
import java.text.DecimalFormat
import java.time.LocalDate

class BillingViewModel : ViewModel() {
    var _emailAddress = MutableLiveData<String>()
    val emailAddress: LiveData<String> = _emailAddress
    var _phoneNumber = MutableLiveData<String>()
    val phoneNumber: LiveData<String> = _phoneNumber
    var _billingAddress = MutableLiveData<String>()
    val billingAddress: LiveData<String> = _billingAddress
    var _billingCity = MutableLiveData<String>()
    var _billingPincode = MutableLiveData<String>()
    var _billingState = MutableLiveData<String>()
    val billingPincode: LiveData<String> = _billingPincode
    val billingCity: LiveData<String> = _billingCity
    val billingState: LiveData<String> = _billingState
    val validate = Validate()
    val TAG = "BillingFragment"
    val _isInformationValid = MutableLiveData<Boolean>()
    val isInformationValid: LiveData<Boolean> = _isInformationValid
    val bookingRepository = FlightBookingRepository()
    val _billingDetail = MutableLiveData<BillingDetail>()
    val billingDetail: LiveData<BillingDetail> = _billingDetail
    private val _isBillingInformationValid = MutableList<Boolean>(5) { false }

    init {
        _isInformationValid.value = false
    }

    //validation method
    fun checkEmail(emil: String): String {
        if (validate.validateUserEmail(emil)) {
            Log.d(TAG, "checkEmail: $emil")
            _isBillingInformationValid[0] = true
            return ""
        } else {
            return "Please enter a valid email"
        }
    }

    //validation method
    fun checkPhoneNumber(phone: String): String {
        if (validate.checkPhoneNumber(phone)) {
            _isBillingInformationValid[0] = true
            Log.d(TAG, "checkPhoneNumber: $phone")
            return ""
        } else if (_phoneNumber.value?.length!! < 12) {
            return "Phone no is not valid"
        } else {
            return "Phone no number can not contain letters"
        }
    }

    //validation method
    fun validateBillingAddress(billingAddress: String?): String {
        if (billingAddress.isNullOrBlank()) {
            return "Billing address cannot be empty."
        } else {
            Log.d(TAG, "validateBillingAddress: $billingAddress")
            _isBillingInformationValid[1] = true
            return ""
        }
    }

    //validation method
    fun validateBillingCity(billingCity: String?): String {
        if (billingCity.isNullOrBlank()) {
            Log.d(TAG, "validateBillingCity: $billingCity")
            return "Billing city cannot be empty."
        } else {
            _isBillingInformationValid[2] = true
            return ""
        }
    }

    //validation method
    fun validateBillingPincode(billingPincode: String?): String {
        if (billingPincode.isNullOrBlank()) {
            Log.d("TAG", "validateBillingPincode: $billingPincode")
            return "Billing pin code cannot be empty."
        } else if (!billingPincode.matches(Regex("^[0-9]{5,6}$"))) {

            return "Billing pin code must be a valid 5 or 6 digit number."
        } else {
            _isBillingInformationValid[3] = true
            return ""
        }
    }

    //validation method
    fun validateBillingState(billingState: String?): String {
        if (billingState.isNullOrBlank()) {
            Log.d(TAG, "validateBillingState: $billingState")
            return "Billing state cannot be empty."
        } else {
            _isBillingInformationValid[4] = true
            return ""
        }
    }

    //method to add data to the database and finishing up booking process
    fun bookTicket(flightDetail: FlightSearch,paymentData: JSONObject): Boolean {
        Log.d(TAG, "bookTicket:flightDetail called")

        if (checkIsDataValid()) {
            //creating billing details object
            createBillingDetails()
            //setting payment details in billing details
            setPaymentDetails(paymentData)
            Log.d(TAG, "bookTicket:FlightDetail true")
            bookingRepository.bookFlightTicket(FlightBook(flightDetail, _billingDetail.value!!))
            return true
        } else {
            Log.d(TAG, "bookTicket:FlightDetail false")
            return false
        }
    }

    //method to set user billing details
    private fun createBillingDetails() {
        if (isInformationValid.value == true) {
            Log.d(TAG, "bookTicket:create billing details true")
            _billingDetail.value = BillingDetail(
                billingAddress = _billingAddress.value.toString(),
                billingCity = _billingCity.value.toString(),
                billingState = _billingState.value.toString(),
                billingPincode = _billingPincode.value.toString(),
                billingEmail = _emailAddress.value.toString(),
                billingDate = LocalDate.now().toString(),
                billingPhoneNumber = _phoneNumber.value!!
            )
        } else {
            Log.d(TAG, "bookTicket: createBillingDetails false")
        }
    }

    //check if all the billing information is valid
    fun checkIsDataValid(): Boolean{
        _isInformationValid.value = _isBillingInformationValid.all { it }
        Log.d(TAG, "checkIsDataValid: ${_isBillingInformationValid.all { it }}")
        Log.d(TAG, "checkIsDataValid: ${_isInformationValid.value}")
        return _isInformationValid.value!!
    }


    //a helper method to remove commas from the price string
    fun removeCommas(numberString: String): Float {
         val formatedString = numberString.replace(",","")
         return formatedString.toFloat()
    }


    //method to set payment details
   fun setPaymentDetails(paymentData: JSONObject){
       val paymentDetails = PaymentDetail(
           paymentStatus = paymentData.getString("paymentStatus"),
           transactionId = paymentData.getString("merchantTransactionId"),
           merchantId = paymentData.getString("merchantId"),
           merchantUserId = paymentData.getString("merchantUserId"),
           amount = paymentData.getString("amount")
       )
       _billingDetail.value?.paymentDetail = paymentDetails
   }
}