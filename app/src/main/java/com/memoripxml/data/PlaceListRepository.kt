package com.memoripxml.data

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

interface PlaceListRepository {
    fun getPlaceList(query: String? = null): Flow<PagingData<PlaceListItem>>
}