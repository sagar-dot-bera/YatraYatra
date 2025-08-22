package com.example.yatrayatra

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.yatrayatra.databinding.FragmentProfileBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    companion object {
        fun newInstance() = ProfileFragment()
    }

    private val viewModel: ProfileViewModel by activityViewModels()
    private lateinit var binding: FragmentProfileBinding

    private lateinit var takeProfilePictureActivityResultLauncher: ActivityResultLauncher<PickVisualMediaRequest>
    private lateinit var sharedPreferences: SharedPreferences


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_profile, container, false)
        binding.profileViewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //setting visibility of end icon mode to invisible
        binding.firstNameInputLayout.isEndIconVisible = false
        binding.lastNameInputLayout.isEndIconVisible = false

        //setting first name and last name to current user's first and last name



        binding.updateProfilePictureButton.setOnClickListener {
            takeProfilePictureActivityResultLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }


        //activity result
        takeProfilePictureActivityResultLauncher =
            registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) {
                    binding.updateProfilePictureImageView.setImageURI(uri)
                    //take permission to use uri later
                    binding.profileUploadingProgressIndicator.visibility = View.VISIBLE
                    val takeFlag =
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
                    try {
                        requireContext().contentResolver.takePersistableUriPermission(uri, takeFlag)
                        lifecycleScope.launch(Dispatchers.IO) {
                            val result = viewModel.updateProfilePicture(uri)
                            Log.d("ProfileFragment", "image upload status $result")


                            withContext(Dispatchers.Main){
                                binding.profileUploadingProgressIndicator.visibility = View.GONE
                                viewModel.setProfilePictureUpdated(true)
                            }

                        }
                        Log.d("ProfileFragment", "image uri $uri")


                    } catch (ex: Exception) {
                        ex.printStackTrace()
                    }


                } else {
                    //do nothing
                }
            }
    }


    private fun setObserver() {
        viewModel.lastName.observe(viewLifecycleOwner) {
            val newLastName = viewModel.lastName.value
            if (newLastName != null && newLastName != viewModel.currentLastName.value) {
                binding.lastNameInputLayout.isEndIconVisible = true
                viewModel.setLastNameUpdated(true)
            }
        }

        viewModel.firstName.observe(viewLifecycleOwner) {
            val newFirstName = viewModel.firstName.value
            if (newFirstName != null && newFirstName != viewModel.currentFirstName.value) {
                binding.firstNameInputLayout.isEndIconVisible = true
                viewModel.setFirstNameUpdated(true)
            }
        }
    }

    //method to set click listener on TextInputLayout endIconMode
    private fun setClickListenerOnEndIconMode() {
        binding.firstNameInputLayout.setEndIconOnClickListener {

            if (viewModel.firstName.value != null) {
                viewModel.updateFirstName(viewModel.firstName.value.toString())
                Log.d("ProfileFragment", "new name ${viewModel.firstName.value}")
                Log.d("ProfileFragment", "first name updated")
            }
        }

        //set up click listener on last name
        binding.lastNameInputLayout.setEndIconOnClickListener {
            if (viewModel.firstName.value != null) {
                viewModel.updateFirstName(viewModel.lastName.value.toString())
                Log.d("ProfileFragment", "new last name ${viewModel.lastName.value}")
                Log.d("ProfileFragment", "first name updated")

            }
        }


    }



    override fun onStart() {
        super.onStart()

        lifecycleScope.launch(Dispatchers.IO) {
            var uri: String? = viewModel.getNewProfileImage()
            Log.d("ProfileFragment","$uri")
            withContext(Dispatchers.Main) {
                setProfilePic(uri)
                uri = null
            }
        }


        viewModel.setUserFirstAndLastName()
        setClickListenerOnEndIconMode()
        setObserver()

        binding.myProfileAppBar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setProfilePic(uri: String?) {
        val defaultImage = getString(R.string.default_image_uri)
        Glide.with(requireContext()).asDrawable().load(Uri.parse(uri)).error(defaultImage)
            .into(binding.updateProfilePictureImageView)
    }

}