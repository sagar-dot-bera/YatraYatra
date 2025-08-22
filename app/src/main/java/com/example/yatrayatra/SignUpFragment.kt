package com.example.yatrayatra

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.FragmentSignUpBinding
import com.example.yatrayatra.repository.UserAuthenticationRepository
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignUpFragment : Fragment() {

    companion object {
        fun newInstance() = SignUpFragment()
    }

    private val viewModel: SignUpViewModel by viewModels()
    private lateinit var binding: FragmentSignUpBinding
    private val userAuthRepository = UserAuthenticationRepository()
    private val firebaseAuth: FirebaseAuth = Firebase.auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_sign_up, container, false)
        binding.signUpViewModel = viewModel
        binding.lifecycleOwner = this
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpObserver()
        setUpPasswordObserver()

        binding.newUserSingUpButton.setOnClickListener {
            binding.linearProgressBar.visibility = View.VISIBLE
            lifecycleScope.launch(Dispatchers.IO) {
                val isUserCreated = viewModel.signUpUser(viewModel.user.value!!)

                if (isUserCreated) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        Log.d("SignUpViewModel", "onAuthChanged: sendVerificationMailCalled ")
                        val emailStatus = userAuthRepository.sendVerificationEmail()

                        withContext(Dispatchers.Main) {
                            if (emailStatus) {
                                binding.linearProgressBar.visibility = View.GONE
                                Log.d("SignUpViewModel", "onAuthChanged: Email Sent")
                                view?.let {
                                    Snackbar.make(
                                        it,
                                        "Verification Email Sent",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            } else {
                                binding.linearProgressBar.visibility = View.GONE
                                Log.d("SignUpViewModel", "onAuthChanged: Email Not Sent")
                                view?.let {
                                    Snackbar.make(
                                        it,
                                        "Unable to send verification email",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                }
                Log.d("SignUpFragment", "user created status $isUserCreated")

                withContext(Dispatchers.Main) {
                    if (!isUserCreated) {
                        binding.linearProgressBar.visibility = View.GONE
                        getView()?.let { it1 ->
                            Snackbar.make(
                                it1,
                                "User Creation Failed User already exists",
                                Snackbar.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        binding.signUpToolBar.setOnClickListener{
            findNavController().popBackStack()
        }

    }

    //password check observer
    @SuppressLint("UseCompatLoadingForDrawables")
    fun setUpPasswordObserver() {
        viewModel.password.observe(viewLifecycleOwner, Observer {
            val checkDigit = viewModel.checkPasswordContainDigit(it)
            if (checkDigit) {
                binding.hasDigitCharacters.setTextColor(resources.getColor(R.color.green, null))
                binding.hasDigitCharacters.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_check_circle,
                    0,
                    0,
                    0
                )
                binding.hasDigitCharacters.compoundDrawables[0].setTint(
                    resources.getColor(
                        R.color.green,
                        null
                    )
                )
            } else {
                binding.hasDigitCharacters.setTextColor(
                    resources.getColor(
                        R.color.md_theme_error,
                        null
                    )
                )
                binding.hasDigitCharacters.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_wrong,
                    0,
                    0,
                    0
                )
                binding.hasDigitCharacters.compoundDrawables[0].setTint(
                    resources.getColor(
                        R.color.md_theme_error,
                        null
                    )
                )
            }
            val checkUpper = viewModel.checkPasswordContainsUpperCase(it)
            if (checkUpper) {
                binding.isPasswordHasOneUpper.setTextColor(resources.getColor(R.color.green, null))
                binding.isPasswordHasOneUpper.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_check_circle,
                    0,
                    0,
                    0
                )
                binding.isPasswordHasOneUpper.compoundDrawables[0].setTint(
                    resources.getColor(
                        R.color.green,
                        null
                    )
                )
            } else {
                binding.isPasswordHasOneUpper.setTextColor(
                    resources.getColor(
                        R.color.md_theme_error,
                        null
                    )
                )
                binding.isPasswordHasOneUpper.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_wrong,
                    0,
                    0,
                    0
                )
                binding.isPasswordHasOneUpper.compoundDrawables[0].setTint(
                    resources.getColor(
                        R.color.md_theme_error,
                        null
                    )
                )
            }
            val checkLower = viewModel.checkPasswordContainLowerCase(it)
            if (checkLower) {
                binding.isPasswordHasOneLower.setTextColor(resources.getColor(R.color.green, null))
                binding.isPasswordHasOneLower.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_check_circle,
                    0,
                    0,
                    0
                )
                binding.isPasswordHasOneLower.compoundDrawables[0].setTint(
                    resources.getColor(
                        R.color.green,
                        null
                    )
                )
            } else {
                binding.isPasswordHasOneLower.setTextColor(
                    resources.getColor(
                        R.color.md_theme_error,
                        null
                    )
                )
                binding.isPasswordHasOneLower.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_wrong,
                    0,
                    0,
                    0
                )
                binding.isPasswordHasOneLower.compoundDrawables[0].setTint(
                    resources.getColor(
                        R.color.md_theme_error,
                        null
                    )
                )
            }

        })

    }

    override fun onPause() {
        super.onPause()

    }


    private fun setUpObserver() {
        viewModel._isEmailValid.observe(viewLifecycleOwner) {
            Log.d("SingUpFragment", "email observer called")
            binding.singUpEmailAddressInputEditTextLayout.error = getString(R.string.invalid_email)
            binding.singUpEmailAddressInputEditTextLayout.isErrorEnabled = !it
        }

        viewModel._isPasswordValid.observe(viewLifecycleOwner) {
            Log.d("SignUpFragment", "password observer called")
            binding.singUpPasswordTextInputEditTextLayout.error =
                getString(R.string.invalid_password)
            binding.singUpPasswordTextInputEditTextLayout.isErrorEnabled = !it
        }

        viewModel._firstName.observe(viewLifecycleOwner) {
            Log.d("SignUpFragment", "first name observer called")
            binding.fistsNameTextInputEditTextLayout.error = "First name can only contain letter"
            binding.fistsNameTextInputEditTextLayout.isErrorEnabled = !it
        }

        viewModel._lastName.observe(viewLifecycleOwner) {
            Log.d("SignUpFragment", "last name observer called")
            binding.lastNameTextInputEditTextLayout.error = "Last name can only contain letter"
            binding.lastNameTextInputEditTextLayout.isErrorEnabled = !it
        }
    }

}