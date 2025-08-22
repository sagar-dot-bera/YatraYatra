package com.example.yatrayatra

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.adapter.SelectTravellerAdapter.OnItemClickListener
import com.example.yatrayatra.adapter.SelectTravellerAdapter
import com.example.yatrayatra.databinding.FragmentTravellersAndClassBinding
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textview.MaterialTextView

class TravellersAndClassFragment : Fragment(), SelectTravellerAdapter.OnItemClickListener {
    private lateinit var binding: FragmentTravellersAndClassBinding
    private val TAG = "TravellersAndClassFragment"
    private val travellerAndClassViewModel by activityViewModels<TravellerAndClassViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_travellers_and_class,
            container,
            false
        )
        val view = binding.root
        binding.lifecycleOwner = this
        binding.travellerViewModel = travellerAndClassViewModel
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        //set up click listener for class button
        setClickListener()
        //method call to set up recycler view
        setUpRecyclerViews()

        binding.travellerAndClassDoneButton.setOnClickListener {
            Log.d(TAG, "onViewCreated: done button clicked")
            val travellerDetailBundle = Bundle()
            travellerDetailBundle.apply {
                putInt("adultTravellerCount", travellerAndClassViewModel.adultTravellerCount.value!!)
                putInt("childrenTravellerCount", travellerAndClassViewModel.childrenTravellerCount.value!!)
                putInt("infantTravellerCount", travellerAndClassViewModel.infantTravellerCount.value!!)
                putString("travellerClass", travellerAndClassViewModel.travellerClass.value!!)
                putInt("totalTravellerCount", travellerAndClassViewModel.totalTravellerCount.value!!)
            }
            parentFragmentManager.setFragmentResult("travellerDetail", travellerDetailBundle)
            findNavController().navigate(R.id.action_travellersAndClassFragment_to_bookFlightFragment)
        }


        binding.travellersAndClassToolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }


    }

    override fun onItemClick(position: Int, view: View, recyclerView: RecyclerView) {
        Log.d(TAG, "onItemClick: $position")

        if (recyclerView == binding.adultTravellerCountRecyclerView) {
            Log.d(TAG, "setAdultCount called")
            setAdultCount(position, view, travellerAndClassViewModel.adultTravellerCount.value!!)
        }

        if (recyclerView == binding.infantsTravellerCountRecyclerView) {
            Log.d(TAG, "setInfantCount called")
            setInfantCount(position, view, travellerAndClassViewModel.infantTravellerCount.value!!)
        }

        if (recyclerView == binding.childTravellerCountRecyclerView) {
            Log.d(TAG, "setChildCount called")
            setChildrenCount(
                position,
                view,
                travellerAndClassViewModel.childrenTravellerCount.value!!
            )
        }
    }

    //method to set infantCount
    private fun setInfantCount(
        newInfantCountPosition: Int,
        view: View,
        currentInfantCountPosition: Int
    ) {
        val infantTextView =
            view.findViewById<MaterialTextView>(R.id.number_of_traveler)//get reference to current text view in infant recycler view
        val cardView =
            view.findViewById<MaterialCardView>(R.id.select_traveler_card_view)//get reference to current card view in infant recycler view
        //setting infants count to view model
        if(currentInfantCountPosition == newInfantCountPosition){
            travellerAndClassViewModel.setInfantTravellerCount(infantTextView.text.toString().toInt())
            //set total traveller count to view model
            travellerAndClassViewModel.setTotalTravellerCount()
            travellerAndClassViewModel.ifSameValue(currentInfantCountPosition)
        } else {
            travellerAndClassViewModel.setInfantTravellerCount(infantTextView.text.toString().toInt())
            //set total traveller count to view model
            travellerAndClassViewModel.setTotalTravellerCount()
        }
        //get reference to current card view in infant recycler view
        cardView.setCardBackgroundColor(resources.getColor(R.color.md_theme_primary, null))

        if (currentInfantCountPosition >= 0) {
            Log.d(TAG, "previous selected value $currentInfantCountPosition")
            binding.infantsTravellerCountRecyclerView.findViewHolderForAdapterPosition(
                currentInfantCountPosition
            )?.itemView?.findViewById<MaterialCardView>(R.id.select_traveler_card_view)
                ?.setCardBackgroundColor(
                    resources.getColor(
                        R.color.md_theme_surfaceContainerLow,
                        null
                    )
                )//change color of previous count
        }
    }

    //method to set adult count and set background color for number
    private fun setAdultCount(
        newAdultCountPosition: Int,
        view: View,
        currentAdultCountPosition: Int
    ) {
        val adultTextView =
            view.findViewById<MaterialTextView>(R.id.number_of_traveler)//get reference to current text view in adult recycler view
        val cardView =
            view.findViewById<MaterialCardView>(R.id.select_traveler_card_view)//get reference to current card view in adult recycler view
        //set adult count to view model
        if(currentAdultCountPosition == newAdultCountPosition){
            travellerAndClassViewModel.setAdultTravellerCount(adultTextView.text.toString().toInt())
            //set total traveller count to view model
            travellerAndClassViewModel.setTotalTravellerCount()
            travellerAndClassViewModel.ifSameValue(currentAdultCountPosition)
        } else {
            travellerAndClassViewModel.setAdultTravellerCount(adultTextView.text.toString().toInt())
            //set total traveller count to view model
            travellerAndClassViewModel.setTotalTravellerCount()
        }


        //get reference to current card view in adult recycler view
        cardView.setCardBackgroundColor(resources.getColor(R.color.md_theme_primary, null))
        if (currentAdultCountPosition >= 0) {
            Log.d(TAG, "previous selected value $currentAdultCountPosition")
            binding.adultTravellerCountRecyclerView.findViewHolderForAdapterPosition(
                currentAdultCountPosition - 1
            )?.itemView?.findViewById<MaterialCardView>(R.id.select_traveler_card_view)
                ?.setCardBackgroundColor(
                    resources.getColor(
                        R.color.md_theme_surfaceContainerLow,
                        null
                    )
                )//change color of previous count
        }

    }

    //method to set children count and set background color for number
    private fun setChildrenCount(
        newChildrenCountPosition: Int,
        view: View,
        currentChildrenCountPosition: Int
    ) {
        val childrenTextView =
            view.findViewById<MaterialTextView>(R.id.number_of_traveler)//get reference to current text view in Children recycler view
        val cardView =
            view.findViewById<MaterialCardView>(R.id.select_traveler_card_view)//get reference to current card view in Children recycler view

        if(newChildrenCountPosition == currentChildrenCountPosition){
            travellerAndClassViewModel.setChildrenTravellerCount(childrenTextView.text.toString().toInt())
            //set total traveller count to view model
            travellerAndClassViewModel.setTotalTravellerCount()
            travellerAndClassViewModel.ifSameValue(currentChildrenCountPosition)
        } else {
            travellerAndClassViewModel.setChildrenTravellerCount(
                childrenTextView.text.toString().toInt()
            )
            //set total traveller count to view model
            travellerAndClassViewModel.setTotalTravellerCount()
        }

        //get reference to current card view in Children recycler view
        cardView.setCardBackgroundColor(resources.getColor(R.color.md_theme_primary, null))
        if (currentChildrenCountPosition >= 0) {
            Log.d(TAG, "previous selected value $currentChildrenCountPosition")
            binding.childTravellerCountRecyclerView.findViewHolderForAdapterPosition(
                currentChildrenCountPosition
            )?.itemView?.findViewById<MaterialCardView>(R.id.select_traveler_card_view)
                ?.setCardBackgroundColor(
                    resources.getColor(
                        R.color.md_theme_surfaceContainerLow,
                        null
                    )
                )//change color of previous count
        }
    }

    //set up click listener for class buttons
    fun setClickListener() {
        binding.premiumEconomyClassButton.setOnClickListener {
            binding.premiumEconomyClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_primary,
                    null
                )
            )
            binding.economyClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_surfaceContainerLow,
                    null
                )
            )
            binding.businessClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_surfaceContainerLow,
                    null
                )
            )
            travellerAndClassViewModel.setTravellerClass("Premium Economy")
        }

        binding.businessClassButton.setOnClickListener {
            binding.businessClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_primary,
                    null
                )
            )
            binding.economyClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_surfaceContainerLow,
                    null
                )
            )
            binding.premiumEconomyClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_surfaceContainerLow,
                    null
                )
            )
            travellerAndClassViewModel.setTravellerClass("Business")
        }

        binding.economyClassButton.setOnClickListener {
            binding.economyClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_primary,
                    null
                )
            )
            binding.businessClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_surfaceContainerLow,
                    null
                )
            )
            binding.premiumEconomyClassButton.setBackgroundColor(
                resources.getColor(
                    R.color.md_theme_surfaceContainerLow,
                    null
                )
            )
            travellerAndClassViewModel.setTravellerClass("Economy")
        }
    }

    private fun setUpRecyclerViews() {
        val numberList = arrayOf(1, 2, 3, 4, 5, 6, 7)
        val infantAndChildCountList = arrayOf(0, 1, 2, 3, 4, 5)

        val adultNumberOfTravellerAdapter =
            SelectTravellerAdapter(binding.adultTravellerCountRecyclerView, this, numberList)
        val childNumberOfTravellerAdapter = SelectTravellerAdapter(
            binding.childTravellerCountRecyclerView,
            this,
            infantAndChildCountList
        )
        val infantNumberOfTravellerAdapter = SelectTravellerAdapter(
            binding.infantsTravellerCountRecyclerView,
            this,
            infantAndChildCountList
        )
        binding.adultTravellerCountRecyclerView.adapter = adultNumberOfTravellerAdapter
        binding.childTravellerCountRecyclerView.adapter = childNumberOfTravellerAdapter
        binding.infantsTravellerCountRecyclerView.adapter = infantNumberOfTravellerAdapter
    }


}