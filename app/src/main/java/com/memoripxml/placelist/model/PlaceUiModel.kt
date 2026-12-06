package com.memoripxml.placelist.model

import com.memoripxml.data.PlaceListItem

data class PlaceUiModel(
    val placeId: String,
    val name: String,
    val address: String,
    val imageUrl: String,
    val aspectRatio: Float
) {
    companion object {
        fun from(place: PlaceListItem): PlaceUiModel {
            return PlaceUiModel(
                placeId = place.id,
                name = place.title,
                address = place.address,
                imageUrl = place.imageUrl,
                aspectRatio = place.thumbnailImageRatio
            )
        }
    }
}
