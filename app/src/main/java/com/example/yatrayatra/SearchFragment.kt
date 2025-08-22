package com.example.yatrayatra

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.adapter.CitySearchAdapter
import com.example.yatrayatra.adapter.HotelSearchAdapter
import com.example.yatrayatra.databinding.FragmentSearchBinding

class SearchFragment : Fragment(), CitySearchAdapter.OnItemClickListener,HotelSearchAdapter.OnItemClickListener{

    companion object {
        fun newInstance() = SearchFragment()
    }

    private val viewModel: SearchViewModel by activityViewModels()
    private lateinit var binding: FragmentSearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_search,container,false)
        binding.lifecycleOwner = this
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getAccessToken(tokenUrl = getString(R.string.token_url),
            clientSecret = getString(R.string.client_secret),
            clientId = getString(R.string.client_id))



        viewModel.searchText.observe(viewLifecycleOwner){
            if(it.length == 3){
                if(binding.searchBarInputEditText.hasFocus()){

                    binding.hotelListRecyclerView.visibility = View.GONE
                    binding.hotelListRecyclerView.adapter = null
                    binding.searchResultsListRecyclerView.visibility = View.VISIBLE
                    viewModel.makeAuthenticatedCall(
                        viewModel.accessToken.value!!,
                        requestUrl = getString(R.string.city_search_api_url,it),
                        search = it
                    )
                }
            }
        }

        viewModel.cityList.observe(viewLifecycleOwner){
            val cityListAdapter = CitySearchAdapter(requireContext(),it,this)
            Log.d("SearchFragment","city list observed")
            binding.searchResultsListRecyclerView.adapter = cityListAdapter
        }

        viewModel.hotelList.observe(viewLifecycleOwner){
            binding.searchLoadingLoader.visibility = View.GONE
            binding.hotelListRecyclerView.visibility = View.VISIBLE
            viewModel.makePixelsRequest(requestUrl = getString(R.string.pixels_photo_search,"hotel building"),apiKey = getString(R.string.pixels_api_key))
        }

        viewModel.photoList.observe(viewLifecycleOwner){
            val hotelSearchAdapter = HotelSearchAdapter(requireContext(),viewModel.hotelList.value!!,this,it)
            binding.hotelListRecyclerView.adapter = hotelSearchAdapter

        }




    }

    override fun onItemClick(position: Int, view: View) {
        binding.searchResultsListRecyclerView.visibility = View.GONE
        binding.searchResultsListRecyclerView.adapter = null
        binding.searchLoadingLoader.visibility = View.VISIBLE
        binding.searchBarInputEditText.clearFocus()
        viewModel._searchText.value = viewModel.cityList.value?.get(position)?.cityName

        viewModel.makeApiRequestForHotelList(accessToken = viewModel.accessToken.value!!,
            requestUrl = getString(R.string.hotel_search,viewModel.cityList.value?.get(position)?.cityCode),
            city = viewModel.cityList.value?.get(position)?.cityName!!)


    }

    override fun onItemClick(position: Int) {

    }


}