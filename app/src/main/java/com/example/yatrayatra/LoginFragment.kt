package com.example.yatrayatra

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.ActivityMainBinding
import com.example.yatrayatra.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {


    private val viewModel: LoginViewModel by viewModels()

    private lateinit var binding: FragmentLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_login,container,false)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //button to navigate to login sub fragment
        binding.loginButton.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_loginSubFragment)
        }
    }


}