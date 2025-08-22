package com.example.yatrayatra.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.yatrayatra.R
import com.example.yatrayatra.model.Hotel
import com.example.yatrayatra.model.Photo


class HotelSearchAdapter(
    private val context: Context,
    private val hotelList: List<Hotel>,
    val listener: OnItemClickListener,
    private val photoArray: List<Photo>
) : RecyclerView.Adapter<HotelSearchAdapter.HotelSearchViewHolder>() {

    inner class HotelSearchViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView),
        View.OnClickListener {
        val hotelNameTextView = itemView.findViewById<TextView>(R.id.hotel_name)
        val hotelFromCityCenterTextView = itemView.findViewById<TextView>(R.id.far_from_city_center)
        val hotelImage = itemView.findViewById<ImageView>(R.id.hotel_search_item_image_view)

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(v: View?) {
            val position = bindingAdapterPosition.takeIf { it != RecyclerView.NO_POSITION }

            if(position != null){
                listener.onItemClick(position)
            }
        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HotelSearchViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.hotel_search_item_view, parent, false)
        return HotelSearchViewHolder(view)
    }

    override fun getItemCount(): Int {
        return hotelList.size
    }

    override fun onBindViewHolder(holder: HotelSearchViewHolder, position: Int) {
        holder.hotelNameTextView.text = hotelList[position].name
        holder.hotelFromCityCenterTextView.text = hotelList[position].fromCityCenter.plus(" Km Far from city center")
        Glide.with(context).load(photoArray[position].landScapeImageUrl).into(holder.hotelImage)
    }

    interface OnItemClickListener {
        fun onItemClick(position: Int)
    }

}