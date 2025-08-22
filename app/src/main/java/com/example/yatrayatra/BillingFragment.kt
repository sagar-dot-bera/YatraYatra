package com.example.yatrayatra

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.FragmentBillingBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.phonepe.intent.sdk.api.B2BPGRequestBuilder
import com.phonepe.intent.sdk.api.PhonePe
import com.phonepe.intent.sdk.api.models.PhonePeEnvironment
import org.json.JSONObject
import java.nio.charset.Charset
import java.security.MessageDigest


class BillingFragment : Fragment() {

    companion object {
        fun newInstance() = BillingFragment()
    }

    private val viewModel: BillingViewModel by viewModels()
    private val flightReviewViewModel: FlightReviewViewModel by activityViewModels()
    private lateinit var binding: FragmentBillingBinding
    private val merchantId =  "PGTESTPAYUAT86"
    private val saltKeys = "96434309-7796-489d-8924-ab56988a6076"
    private val saltIndex = "1"
    var apiEndPoint: String = "/pg/v1/pay"
    var B2B_PG_REQUEST_CODE: Int = 1
    private lateinit var paymentResultLauncher: ActivityResultLauncher<Intent>
    private val TAG = "BillingFragment"
    private val paymentPayload = JSONObject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_billing,container,false)
        binding.viewModel = viewModel
        binding.flightReviewViewModel = flightReviewViewModel
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentUser  = Firebase.auth.currentUser // stores current user


        //click listener to start payment process
        binding.doneButton.setOnClickListener{
           if(currentUser != null){
               //check user details
               viewModel.checkIsDataValid()
               if(viewModel.isInformationValid.value!!){
                   val amount = viewModel.removeCommas(flightReviewViewModel.flightDetails.value?.price?.grandTotal!!)
                   val contact = viewModel.phoneNumber.value!!

                   Log.d(TAG, "onViewCreated: $amount")
                   //make call to payment process
                   makePayment(amount,contact.substring(3))
               } else {
                   Snackbar.make(requireView(),"Please fill all the details",Snackbar.LENGTH_LONG).show()
               }
           } else {
               //ask user to login if not logged in
               MaterialAlertDialogBuilder(requireContext()).setTitle(getString(R.string.email_verification))
                   .setMessage("You have to login first to book ticket")
                   .setPositiveButton("Ok") { dialog, _ ->
                       findNavController().popBackStack(R.id.loginFragment,false)
                   }.setBackgroundInsetBottom(30)
                   .setBackgroundInsetEnd(30)
                   .setBackgroundInsetTop(30)
                   .setBackgroundInsetStart(30)
                   .show()
           }
        }
        setUpObservers()

        //register activity result of payment process
        paymentResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            Snackbar.make(requireView(),"Payment Successful",Snackbar.LENGTH_LONG).show()
        }

        binding.billingAppBar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

    }

    //method to set up observer
    private fun setUpObservers(){


        viewModel.emailAddress.observe(viewLifecycleOwner){
            Log.d("BillingFragment", "setUpObservers: $it")
            val error = viewModel.checkEmail(it)
            if(error == ""){
                binding.billingEmailAddressInputEditTextLayout.isErrorEnabled = false
                binding.billingEmailAddressInputEditTextLayout.error = null
            } else {
                binding.billingEmailAddressInputEditTextLayout.isErrorEnabled = true
                binding.billingEmailAddressInputEditTextLayout.error = error
            }


        }

        viewModel.phoneNumber.observe(viewLifecycleOwner){
            Log.d("BillingFragment", "setUpObservers: $it")
            val error = viewModel.checkPhoneNumber(it)

            if(error == ""){
                binding.billingPhoneNumberInputEditTextLayout.isErrorEnabled = false
                binding.billingPhoneNumberInputEditTextLayout.error = null
            } else {
                binding.billingPhoneNumberInputEditTextLayout.isErrorEnabled = true
                binding.billingPhoneNumberInputEditTextLayout.error = error
            }
        }

        viewModel.billingAddress.observe(viewLifecycleOwner){
            Log.d("BillingFragment", "setUpObservers: $it")
            val error = viewModel.validateBillingAddress(it)

            if(error == ""){
                binding.billingAddressInputEditTextLayout.isErrorEnabled = false
                binding.billingPhoneNumberInputEditTextLayout.error = null
            } else {
                binding.billingAddressInputEditTextLayout.isErrorEnabled = true
                binding.billingAddressInputEditTextLayout.error = error
            }

        }

        viewModel.billingCity.observe(viewLifecycleOwner){
            Log.d("BillingFragment", "setUpObservers: $it")
            val error = viewModel.validateBillingCity(it)
            if(error == ""){
                binding.billingCityInputEditTextLayout.isErrorEnabled = false
                binding.billingCityInputEditTextLayout.error = null
            } else {
                binding.billingCityInputEditTextLayout.isErrorEnabled = true
                binding.billingCityInputEditTextLayout.error = error
            }
        }

        viewModel.billingPincode.observe(viewLifecycleOwner){
            Log.d("BillingFragment", "setUpObservers: $it")
            val error = viewModel.validateBillingPincode(it)

            if(error == ""){
                binding.pincodeInputEditTextLayout.isErrorEnabled = false
                binding.pincodeInputEditTextLayout.error = null
            } else {
                binding.pincodeInputEditTextLayout.isErrorEnabled = true
                binding.pincodeInputEditTextLayout.error = error
            }
        }

        viewModel.billingState.observe(viewLifecycleOwner){
            Log.d("BillingFragment", "setUpObservers: $it")
            val error = viewModel.validateBillingState(it)

            if(error == ""){
                binding.stateAddressInputEditTextLayout.isErrorEnabled = false
                binding.stateAddressInputEditTextLayout.error = null
            } else {
                binding.stateAddressInputEditTextLayout.isErrorEnabled = true
                binding.stateAddressInputEditTextLayout.error = error
            }
        }


    }

    //method to make payment using phone pay
    private fun makePayment(amount: Float,contact: String){

        try {
            Log.d("BillingFragment","makePayment invoked")
            PhonePe.init(requireContext(),PhonePeEnvironment.SANDBOX,merchantId,null)


            paymentPayload.put("merchantId",merchantId)
            paymentPayload.put("merchantTransactionId","T".plus(System.currentTimeMillis().toString()))
            paymentPayload.put("merchantUserId","MIUD".plus(System.currentTimeMillis().toString()))
            paymentPayload.put("amount",(amount * 100))
            paymentPayload.put("callbackUrl", "https://webhook.site/16ac7c57-c0a0-46ed-abb9-5c6e52b27bb5")
            paymentPayload.put("mobileNumber",contact)
            val paymentInstrument = JSONObject()
            paymentInstrument.put("type","PAY_PAGE")
            paymentPayload.put("paymentInstrument",paymentInstrument)

            val encodedPayload = Base64.encodeToString(paymentPayload.toString().toByteArray(Charset.defaultCharset()),Base64.NO_WRAP)

            val checkSum = sha256(encodedPayload + apiEndPoint + saltKeys) + "###1"
            Log.d(TAG, checkSum)
            val b2BPGRequest = B2BPGRequestBuilder()
                .setData(encodedPayload)
                .setChecksum(checkSum)
                .setUrl(apiEndPoint)
                .build()

//            paymentResultLauncher.launch(PhonePe.getImplicitIntent(activity,b2BPGRequest,"")!!)
            startActivityForResult(PhonePe.getImplicitIntent(activity, b2BPGRequest,"com.phonepe.simulator")!!,1);

        } catch (ex: Exception){
            ex.printStackTrace()
        }

    }

    //method to convert string to sha256
    private fun sha256(encodedPayload: String): String{
        Log.d(TAG,"sha256 invoked")
        val byteArray = encodedPayload.toByteArray(Charset.defaultCharset())

        val messageDigest = MessageDigest.getInstance("SHA-256")


        val byteHash = messageDigest.digest(byteArray)

        return  byteHash.joinToString("") { "%02x".format(it) }
    }

    //listener to get result of payment process
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == B2B_PG_REQUEST_CODE) {
            paymentPayload.put("paymentStatus","Successful")
            flightReviewViewModel.flightDetails.value?.let { it1 -> viewModel.bookTicket(it1,paymentPayload) }
            Log.d("BillingFragment", "onViewCreated: ${flightReviewViewModel.flightDetails.value}")
            Snackbar.make(requireView(),"Booking Done",Snackbar.LENGTH_LONG).show()
        }
    }


    fun setValidationError(){

    }




}