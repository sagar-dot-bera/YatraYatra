package com.example.yatrayatra

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import android.view.Display
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.adapter.PlacesImageAdapter
import com.example.yatrayatra.adapter.DoPlacesAdapter
import com.example.yatrayatra.databinding.FragmentPlaceDescriptionBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PlaceDescriptionFragment : Fragment() {

    companion object {
        fun newInstance() = PlaceDescriptionFragment()
    }

    private val viewModel: PlaceDescriptionViewModel by viewModels()
    private lateinit var binding: FragmentPlaceDescriptionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_place_description, container, false)
        binding.lifecycleOwner = this
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }


    override fun onStart() {
        super.onStart()

        binding.placesToolBar.setNavigationOnClickListener {
            findNavController().popBackStack();
        }

        val placeName = requireArguments().getString("placeName")
        Log.d("PlaceDescription","place name $placeName")
        lifecycleScope.launch(Dispatchers.IO) {
           try {
               Log.d("PlaceDescription","place name $placeName fetching details")
               assert(placeName != null)
               viewModel.getPlaceDescription(placeName!!)
           } catch (ex: Exception){
               ex.printStackTrace()
               Log.d("PlaceDescription","place name $placeName failed")
           }

           withContext(Dispatchers.Main){
               Log.d("PlaceDescription","place name $placeName fetched")
               binding.progressIndicatorCardView.visibility = View.GONE
               binding.doAboutTextView.visibility = View.VISIBLE
               binding.doPlaceRecyclerView.visibility = View.VISIBLE
               binding.placePhotoRecyclerView.visibility = View.VISIBLE
               binding.aboutPlaceTextView.visibility = View.VISIBLE
               binding.placeName.visibility = View.VISIBLE
               binding.aboutPlaceTextView.visibility = View.VISIBLE
               binding.doTextView.visibility = View.VISIBLE

           }

        }

        viewModel.placeDescription.observe(viewLifecycleOwner)  {
            binding.aboutPlaceTextView.text = it.aboutPlace
            binding.placeName.text = it.placeName

            binding.placePhotoRecyclerView.adapter = PlacesImageAdapter(it.placeImages)
            binding.doPlaceRecyclerView.adapter = DoPlacesAdapter(requireContext(),it.doAboutPlaceImages,it.doAboutPlaceName)
        }



    }
}