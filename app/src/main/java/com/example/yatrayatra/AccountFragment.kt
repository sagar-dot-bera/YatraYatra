package com.example.yatrayatra

import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.bumptech.glide.Glide
import com.example.yatrayatra.databinding.FragmentAccountBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AccountFragment : Fragment() {


    private val viewModel: AccountViewModel by viewModels() //Account view model reference
    private lateinit var binding: FragmentAccountBinding //Account fragment binding
    private val auth: FirebaseAuth = FirebaseAuth.getInstance() //Firebase auth reference
    private val profileViewModel: ProfileViewModel by activityViewModels()
    private lateinit var sharedPreferences: SharedPreferences
    private final val TAG = "AccountFragment"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //call to isUserSingedIn function in viewModel


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_account, container, false)
        binding.lifecycleOwner = this
        val view = binding.root
        return view
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //if user is not singed in navigate to login fragment

        //check if user signed in or  not if not
        if (auth.currentUser == null) {
            findNavController().navigate(R.id.action_accountFragment_to_loginFragment)
        }

        //sing out currently logged in user
        binding.singOutButton.setOnClickListener {
            //dialog to aks user if he want's to log out
            context?.let { it1 ->
                Log.d("AccountFragment", "onViewCreated: Sign Out Button Clicked")
                MaterialAlertDialogBuilder(it1).setTitle("Sign Out")
                    .setMessage(getString(R.string.sign_out_message))
                    .setPositiveButton("Yes") { dialog, _ ->
                        FirebaseAuth.getInstance().signOut()
                        findNavController().navigate(R.id.action_accountFragment_to_loginFragment)
                        dialog.dismiss()
                    }.setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }.setBackgroundInsetBottom(30).show()
            }

        }


        //click listener to take user to booking fragment
        binding.bookingDetailTile.setOnClickListener {
            Log.d("AccountFragment", "onViewCreated: Booking Detail Tile Clicked")
            findNavController().navigate(R.id.action_accountFragment_to_bookingFragment)
        }

        //click listener to take user to account fragment
        binding.accountDetailTile.setOnClickListener {
            findNavController().navigate(R.id.action_accountFragment_to_profileFragment)
        }

    }


    override fun onResume() {
        super.onResume()
        //call to update user details function in viewModel if there any change
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                viewModel.getNewProfileImage()
            } catch (e: Exception) {
                Log.d(TAG, "onStart: ${e.message}")
            }

        }
    }

    override fun onStart() {
        super.onStart()

       //call to update user profile detail
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                //call to fetch user details from database to fetch user information
                viewModel.getNewProfileImage()
            } catch (e: Exception) {
                Log.d(TAG, "onStart: ${e.message}")
            }

        }

        if (profileViewModel.isProfilePictureUpdated.value == true && profileViewModel.isProfilePictureUpdated.value != null) {
            try {
                //if user has updated profile details then call to data base for updated details
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.getNewProfileImage()
                }
            }catch (ex: Exception) {
                Log.d(TAG, "onStart: ${ex.message}")
            }

        }

        //observer to notify thar details a fetched and ready to use
        viewModel.user.observe(viewLifecycleOwner) { user ->
            setProfilePic(user.userProfileImage)
        }

    }


    //method to set profile pic
    private fun setProfilePic(uri: String?) {
        Log.d(TAG, "set profile invoked")
        val defaultImage = getString(R.string.default_image_uri)
        Glide.with(requireContext()).asDrawable().load(Uri.parse(uri))
            .placeholder(R.drawable.default_profile_image).error(defaultImage)
            .into(binding.accountImageView)
    }


}