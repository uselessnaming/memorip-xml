package com.memoripxml.placelist.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.memoripxml.databinding.ItemPlaceBinding
import com.memoripxml.placelist.model.PlaceUiModel

class PlaceViewHolder private constructor(
    private val binding: ItemPlaceBinding,
    onItemClick: (placeId: String) -> Unit
): RecyclerView.ViewHolder(binding.root) {

    private var boundPlaceId: String? = null

    init { binding.root.setOnClickListener { boundPlaceId?.let(onItemClick) } }

    fun bind(place: PlaceUiModel) {
        boundPlaceId = place.placeId
        val context = binding.root.context

        binding.tvPlaceName.text = place.name.ifBlank { context.getString(R.string.place_list_no_title) }
        binding.tvPlaceAddress.text = place.address.ifBlank{ context.getString(R.string.place_list_no_address_title) }

        binding.ivPlaceImage.updateLayoutParams<ConstraintLayout.LayoutParams> {
            dimensionRatio = place.aspectRatio.toString()
        }
        binding.ivPlaceImage.contentDescription = place.name
        binding.ivPlaceImage.load(place.imageUrl) { crossfade(true) }
    }

    companion object {
        fun create(parent: ViewGroup, onItemClick: (String) -> Unit): PlaceViewHolder {
            val binding = ItemPlaceBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return PlaceViewHolder(binding, onItemClick)
        }
    }
}