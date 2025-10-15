package com.codepath.campgrounds

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.codepath.campgrounds.databinding.ItemParkBinding

class ParksAdapter(private val parks: List<Park>) :
    RecyclerView.Adapter<ParksAdapter.ParkViewHolder>() {

    inner class ParkViewHolder(val binding: ItemParkBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParkViewHolder {
        val binding = ItemParkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ParkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ParkViewHolder, position: Int) {
        val park = parks[position]
        holder.binding.tvParkName.text = park.name
        holder.binding.tvParkDescription.text = park.description

        // Only load image if imageUrl is not empty
        if (park.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(park.imageUrl)
                .into(holder.binding.ivParkImage)
        } else {
            holder.binding.ivParkImage.setImageDrawable(null) // clear any previous image
        }
    }

    override fun getItemCount(): Int = parks.size
}
