package com.example.yatrayatra.adapter

import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.yatrayatra.R

class DoPlacesAdapter(
    val context: android.content.Context,
    val photoList: List<String>,
    val placeList: List<String>,
) : RecyclerView.Adapter<DoPlacesAdapter.DoPlacesViewHolder>() {
    inner class DoPlacesViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView = itemView.findViewById<ImageView>(R.id.do_place_image_view)
        val placeName = itemView.findViewById<TextView>(R.id.do_about_place_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoPlacesViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.do_about_places_layout, parent, false)
        return DoPlacesViewHolder(view)
    }

    override fun getItemCount(): Int {

        return photoList.size
    }

    override fun onBindViewHolder(holder: DoPlacesViewHolder, position: Int) {
       try {
           val imageUri = photoList[position]
           Log.d("DoPlacesAdapter", "onBindViewHolder: $imageUri")
           Glide.with(context).asDrawable().load(imageUri).error(R.drawable.berserk_guts).into(holder.imageView)
           holder.placeName.text = placeList[position]
           Log.d("DoPlacesAdapter", "onBindViewHolder: place name ${placeList[position]}")
       } catch (ex: Exception){
           Log.d("DoPlacesAdapter", "onBindViewHolder: at position $position")
           ex.printStackTrace()
           Log.d("DoPlacesAdapter", "onBindViewHolder: message ${ex.cause}")
       }
    }

}