package com.example.yatrayatra.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.R
import com.example.yatrayatra.model.HotelCity

class CitySearchAdapter(
    val context: android.content.Context,
    private val cityList: List<HotelCity>,
    val listener: OnItemClickListener
) : RecyclerView.Adapter<CitySearchAdapter.CitySearchViewHolder>(){

    inner class CitySearchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),View.OnClickListener{
        val cityNameTextView: TextView
        val countryCode: TextView



        init {
            Log.d("CityAndAirportAdapter","view holder created data set size ${cityList.size}")
            itemView.setOnClickListener(this)
            cityNameTextView = itemView.findViewById<TextView>(R.id.city_name_text_view)
            countryCode = itemView.findViewById<TextView>(R.id.country_code_name_text_view)

        }

        override fun onClick(v: View?) {
            val position = bindingAdapterPosition

            if (position != RecyclerView.NO_POSITION){
                listener.onItemClick(position,itemView)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitySearchViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.hotel_city_search_layout,parent,false)
        val cityAndAirportViewHolder = CitySearchViewHolder(view)
        return cityAndAirportViewHolder
    }

    override fun getItemCount(): Int {
        return cityList.size
    }

    override fun onBindViewHolder(holder: CitySearchViewHolder, position: Int) {
        holder.cityNameTextView.text = cityList[position].cityName
        holder.countryCode.text = cityList[position].countryCode
    }

    interface OnItemClickListener{
        fun onItemClick(position: Int,view: View)
    }
}
