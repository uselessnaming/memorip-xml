package com.memoripxml.placelist.adapter

import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import com.memoripxml.placelist.model.PlaceUiModel

class PlacePagingAdapter(
    private val onItemClick: (placeId: String) -> Unit
): PagingDataAdapter<PlaceUiModel, PlaceViewHolder>(PlaceDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceViewHolder {
        return PlaceViewHolder.create(parent, onItemClick)
    }

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) {
        getItem(position)?.let(holder::bind)
    }
    private object PlaceDiffCallback: DiffUtil.ItemCallback<PlaceUiModel>() {
        override fun areItemsTheSame(oldItem: PlaceUiModel, newItem: PlaceUiModel): Boolean = oldItem.placeId == newItem.placeId
        override fun areContentsTheSame(oldItem: PlaceUiModel, newItem: PlaceUiModel): Boolean = oldItem == newItem
    }
}