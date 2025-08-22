package com.example.yatrayatra.adapter

import android.content.Context
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.example.yatrayatra.R
import com.example.yatrayatra.model.ExploreCity

class ExplorePlacesAdapter(
    val context: Context,
    val cityList: List<ExploreCity>,
    val listener: OnItemClickListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {



    inner class PhotoViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView),
        View.OnClickListener {
        val imageView: ImageView = itemView.findViewById<ImageView>(R.id.explore_places_image_view)
        val placeName: TextView = itemView.findViewById<TextView>(R.id.explore_place_name)

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(v: View?) {
            val position = bindingAdapterPosition.takeIf { it != RecyclerView.NO_POSITION }
            if (position != null) {
                listener.onItemClick(position, cityList[position].name!!)
                Log.d("ExplorePlacesAdapter", "onItemClick: $position ${cityList[position].name}")
            }
        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.explore_places_layout, parent, false)
        return PhotoViewHolder(view)

    }

    override fun getItemCount(): Int {
        return cityList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        if (holder is PhotoViewHolder) {
            Glide.with(context).load(Uri.parse(cityList[position].imageUrl)).into(holder.imageView)
            holder.placeName.text = cityList[position].name
        }

    }




    interface OnItemClickListener {
        fun onItemClick(position: Int, placeName: String)
    }


}