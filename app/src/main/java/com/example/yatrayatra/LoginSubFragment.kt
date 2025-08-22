package com.example.yatrayatra

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.yatrayatra.databinding.FragmentLoginSubBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginSubFragment : Fragment() {


    private val viewModel: LoginSubViewModel by viewModels()
    private lateinit var binding: FragmentLoginSubBinding //view binding reference
    private val auth = Firebase.auth
    private lateinit var authStateListener: AuthStateListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginSubBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fun authStatChange(firebaseAuth: FirebaseAuth) {
            val currentUser = auth.currentUser //getting current user

            //check if user is not null
            if (currentUser != null) {
                findNavController().navigate(R.id.action_loginSubFragment_to_accountFragment,null, navOptions {
                    popUpTo(R.id.loginFragment) {inclusive = true}
                } )
                auth.removeAuthStateListener(authStateListener);
            }
        }
        //listener to listen to auth state change of current user
        authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            authStatChange(firebaseAuth)
        }

        //attaching listener to auth
        auth.addAuthStateListener(authStateListener)



        //click listener to take user to user google sing in fragment
        binding.continueWithGoogleButton.setOnClickListener {
           lifecycleScope.launch(Dispatchers.IO) {
               val result = viewModel.beginSingIn(requireActivity())
           }
        }

        //take user to login with email fragment when user click on continue with email button
        binding.continueWithEmailButton.setOnClickListener {
            findNavController().navigate(R.id.action_loginSubFragment_to_loginWithEmailFragment)
            auth.removeAuthStateListener(authStateListener)
        }
    }

    override fun onDetach() {
        super.onDetach()

    }


}