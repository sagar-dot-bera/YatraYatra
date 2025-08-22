package com.example.yatrayatra

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.FragmentPasswordResetBinding

class PasswordResetFragment : Fragment() {

    companion object {
        fun newInstance() = PasswordResetFragment()
    }


    private val viewModel: PasswordResetViewModel by viewModels()
    private var _binding: FragmentPasswordResetBinding? = null
    private val binding get() = _binding!!
    private val TAG = "PasswordResetFragment"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_password_reset, container, false)
        binding.lifecycleOwner = this
        binding.passwordResetViewModel = viewModel

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.isMailValid.observe(viewLifecycleOwner) {
            if(!it){
                binding.passwordResetInputEditTextLayout.isErrorEnabled = true
                binding.passwordResetInputEditTextLayout.error = "Enter a valid email"
            } else {
                binding.passwordResetInputEditTextLayout.isErrorEnabled = false
                binding.passwordResetInputEditTextLayout.error = null
            }
        }

        viewModel.userEmail.observe(viewLifecycleOwner) {
            viewModel.setIsMailValid()
            Log.d("PasswordResetFragment", "onViewCreated: ${viewModel.isMailValid.value}")
        }

        binding.sendEmailButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
