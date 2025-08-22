package com.example.yatrayatra.adapter

import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.R
import com.example.yatrayatra.model.City
import com.google.api.Context

class CityAndAirportAdapter(
    val context: Activity,
    private val cityList: List<City>,
    val listener: OnItemClickListener
) : RecyclerView.Adapter<CityAndAirportAdapter.CityAndAirportViewHolder>(){

    inner class CityAndAirportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),View.OnClickListener{
        val cityNameTextView: TextView
        val airportCodeTextView: TextView
        val airportName: TextView


        init {
            Log.d("CityAndAirportAdapter","view holder created data set size ${cityList.size}")
            itemView.setOnClickListener(this)
            cityNameTextView = itemView.findViewById<TextView>(R.id.city_name_text_view)
            airportCodeTextView = itemView.findViewById<TextView>(R.id.airport_code_text_view)
            airportName = itemView.findViewById<TextView>(R.id.airport_name_text_view)

        }

        override fun onClick(v: View?) {
            val position = bindingAdapterPosition

            if (position != RecyclerView.NO_POSITION){
                listener.onItemClick(position)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityAndAirportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.city_search_item_layout,parent,false)
        val cityAndAirportViewHolder = CityAndAirportViewHolder(view)
        return cityAndAirportViewHolder
    }

    override fun getItemCount(): Int {
        return cityList.size
    }

    override fun onBindViewHolder(holder: CityAndAirportViewHolder, position: Int) {
        holder.cityNameTextView.text = context.getString(R.string.city_and_country_name,cityList[position].cityName,cityList[position].countryName)
        holder.airportCodeTextView.text = cityList[position].airportCode
        holder.airportName.text = cityList[position].airportName
    }

    interface OnItemClickListener{
        fun onItemClick(position: Int)
    }
}
