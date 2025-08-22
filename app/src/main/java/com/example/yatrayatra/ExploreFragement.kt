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
import com.bumptech.glide.Glide
import com.example.yatrayatra.adapter.ExplorePlacesAdapter
import com.example.yatrayatra.databinding.FragmentExploreFragementBinding
import com.example.yatrayatra.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExploreFragement : Fragment(), ExplorePlacesAdapter.OnItemClickListener {


    companion object {
        fun newInstance() = ExploreFragement()
    }

    private val viewModel: ExploreFragementViewModel by viewModels()
    private lateinit var binding: FragmentExploreFragementBinding
    private val profileViewModel: ProfileViewModel by activityViewModels()
    private lateinit var sharedPreferences: SharedPreferences
    val currentUser = Firebase.auth.currentUser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_explore_fragement, container, false)
        binding.lifecycleOwner = this
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

    override fun onStart() {
        super.onStart()
        //setting user profile image and user name on initial load of the fragment
        setUserDetailsFromDataBase()
        binding.indiaShimmerLayout.startShimmer()
        binding.europeShimmerLayout.startShimmer()
        binding.latinShimmerLayout.startShimmer()
        binding.arabiaShimmerLayout.startShimmer()

        //load profile date from again if user profile is updated
        if (profileViewModel.isProfilePictureUpdated.value == true
            && profileViewModel.isLastNameUpdated.value == true
            && profileViewModel.isFirstNameUpdated.value == true
        ) {
            //gets data from user profile
            setUserDetailsFromDataBase()
        }

        //setting upi observers and image list
        setUpObserver()
        setUpCityList()


        //setting user details on view
        viewModel.user.observe(viewLifecycleOwner) { user ->
            binding.avatarShimmer.stopShimmer()
            binding.avatarShimmer.visibility = View.INVISIBLE
            binding.exploreProfilePictureImageView.visibility = View.VISIBLE
            setUserDetailsOnViews(user)
        }
    }

    override fun onResume() {
        super.onResume()
        setUserDetailsFromDataBase()
        Log.d("ExploreFragement", "onResume: called")
    }

    override fun onPause() {
        super.onPause()
    }


    //method to set up observers for live data
    private fun setUpObserver() {
        viewModel.indiaCityList.observe(viewLifecycleOwner) {
            binding.indiaShimmerLayout.stopShimmer()
            binding.indiaShimmerLayout.visibility =  View.INVISIBLE
            binding.indiaRecyclerView.visibility = View.VISIBLE
            val cityList = resources.getStringArray(R.array.india_cities).toList()
            val photoAdapter = context?.let { it1 ->
                viewModel.indiaCityList.value?.let { it2 ->
                    ExplorePlacesAdapter(
                        it1,
                        it2,
                        this
                    )
                }
            }

            binding.indiaRecyclerView.adapter = photoAdapter
        }

        viewModel.latinCityList.observe(viewLifecycleOwner) {
            binding.latinShimmerLayout.stopShimmer()
            binding.latinShimmerLayout.visibility =  View.INVISIBLE
            binding.latinRecyclerView.visibility = View.VISIBLE
            //setting image in recycler view
            val cityList = resources.getStringArray(R.array.latin_america_cities).toList()
            val photoAdapter = context?.let { it1 ->
                viewModel.latinCityList.value?.let { it2 ->
                    ExplorePlacesAdapter(
                        it1,
                        it2,
                        this@ExploreFragement
                    )
                }
            }
            binding.latinRecyclerView.adapter = photoAdapter


        }

        viewModel.europeCityList.observe(viewLifecycleOwner) {
            binding.europeShimmerLayout.stopShimmer()
            binding.europeShimmerLayout.visibility = View.INVISIBLE
            binding.europeRecyclerView.visibility = View.VISIBLE
            val cityList = resources.getStringArray(R.array.europe_cities).toList()

            val photoAdapter = context?.let { it1 ->
                viewModel.europeCityList.value?.let { it2 ->
                    ExplorePlacesAdapter(
                        it1,
                        it2,
                        this@ExploreFragement
                    )
                }
            }
            binding.europeRecyclerView.adapter = photoAdapter

        }

        viewModel.arabiaCityList.observe(viewLifecycleOwner) {
            binding.arabiaShimmerLayout.stopShimmer()
            binding.arabiaShimmerLayout.visibility = View.INVISIBLE
            binding.arabiaRecyclerView.visibility = View.VISIBLE
            val cityList = resources.getStringArray(R.array.arabia_cities).toList()
            val photoAdapter = context?.let { it1 ->
                viewModel.arabiaCityList.value?.let { it2 ->
                    ExplorePlacesAdapter(
                        it1,
                        it2,
                        this@ExploreFragement
                    )
                }
            }
            binding.arabiaRecyclerView.adapter = photoAdapter

        }
    }

    override fun onItemClick(position: Int, placeName: String) {
        val placeData = Bundle()
        placeData.putString("placeName", placeName)

        findNavController().navigate(
            R.id.action_exploreFragement_to_placeDescriptionFragment,
            placeData
        )
    }


    //method to set image data from datasource to be displayed on recycler views
    private fun setUpCityList() {
        lifecycleScope.launch(Dispatchers.IO){
            val indiaCityList = viewModel.fetchCityList("indianCities")
            val latinCityList = viewModel.fetchCityList("latinCities")
            val europeCityList = viewModel.fetchCityList("europeanCities")
            val arabiaCityList = viewModel.fetchCityList("arabianCities")


            withContext(Dispatchers.Main){
                viewModel.setIndiaPhotoList(indiaCityList)
                viewModel.setEuropePhotoList(europeCityList)
                viewModel.setLatinPhotoList(latinCityList)
                viewModel.setArabiaPhotoList(arabiaCityList)

            }
        }
    }



    override fun onStop() {
        super.onStop()

    }


    //method to setup user details on views
    private fun setUserDetailsOnViews(user: User) {
        val defaultImageUri = getString(R.string.default_image_uri)
        Glide.with(requireContext()).asDrawable().load(Uri.parse(user.userProfileImage))
            .error(defaultImageUri).into(binding.exploreProfilePictureImageView)
        binding.userNameTextView.text = user.firstName.plus(" ").plus(user.lastName)
    }

    //method to fetch data from database and set user details
    private fun setUserDetailsFromDataBase() {
        val currentUser = Firebase.auth.currentUser
        lifecycleScope.launch(Dispatchers.IO) {
            Log.d("Explore","user details fetched")
            if (currentUser != null) {
                viewModel.setUser()
            } else {
                withContext(Dispatchers.Main) {
                    binding.avatarShimmer.stopShimmer()
                    binding.avatarShimmer.visibility = View.INVISIBLE
                    binding.exploreProfilePictureImageView.visibility = View.VISIBLE
                    binding.userNameTextView.text = getString(R.string.guest_text)
                    val imageUri = getString(R.string.default_image_uri)
                    Glide.with(requireContext()).asDrawable().load(imageUri)
                        .into(binding.exploreProfilePictureImageView)
                }
            }
        }
    }
}