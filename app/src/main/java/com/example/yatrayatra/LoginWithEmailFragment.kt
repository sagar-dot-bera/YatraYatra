package com.example.yatrayatra

import android.app.Dialog
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import android.view.Display
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.FragmentLoginBinding
import com.example.yatrayatra.databinding.FragmentLoginWithEmailBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.dialog.MaterialDialogs
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginWithEmailFragment : Fragment() {

    private val viewModel: LoginWithEmailViewModel by viewModels()
    private val firebaseAuth = Firebase.auth
    //reference to binding class
    private lateinit var binding: FragmentLoginWithEmailBinding
    val TAG = "LoginWithViewModel"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentLoginWithEmailBinding.inflate(inflater,container,false)
        val view = binding.root
        binding.logInWithEmailViewModel = viewModel
        binding.lifecycleOwner = this
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fun onAuthChanged(firebaseAuth: FirebaseAuth) {
            val currentUser = firebaseAuth.currentUser

            if (currentUser != null) {
                if (currentUser.isEmailVerified) {
                    Log.d(TAG, "user logged in")
                    if(isAdded){
                        findNavController().popBackStack(R.id.accountFragment, false)
                    }
                } else {
                    firebaseAuth.signOut()
                    Log.d(TAG, "user login failed")

                        MaterialAlertDialogBuilder(requireContext()).setTitle(getString(R.string.email_verification))
                            .setMessage(getString(R.string.verification_email_message))
                            .setPositiveButton("Ok") { dialog, _ ->
                                dialog.dismiss()
                            }.setBackgroundInsetBottom(30)
                            .setBackgroundInsetEnd(30)
                            .setBackgroundInsetTop(30)
                            .setBackgroundInsetStart(30)
                            .show()

                }
            }
        }


        val authListener = FirebaseAuth.AuthStateListener() {
            firebaseAuth -> onAuthChanged(firebaseAuth)
        }

        firebaseAuth.addAuthStateListener(authListener)

        binding.signUpButton.setOnClickListener {
            findNavController().navigate(R.id.action_loginWithEmailFragment_to_signUpFragment)
            firebaseAuth.removeAuthStateListener(authListener)
        }

        binding.forgotPasswordTextView.setOnClickListener {
            findNavController().navigate(R.id.action_loginWithEmailFragment_to_passwordResetFragment)
        }

        //handles login og user
        binding.loginButton.setOnClickListener{
            lifecycleScope.launch(Dispatchers.IO) {
                val statusOfLogin = viewModel.loginUser(viewModel.user.value!!)

                withContext(Dispatchers.Main){
                    if(statusOfLogin){
                        Log.d(TAG,"Login Successful")
                    } else {
                        Log.d(TAG,"Login Failed")
                        Snackbar.make(view,"Login Failed User does not exist or invalid credentials",Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }


    }





    override fun onDetach() {
        super.onDetach()

    }
}