package com.memoripxml.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

class FakePlaceRepository: PlaceListRepository {
    override fun getPlaceList(query: String?): Flow<PagingData<PlaceListItem>> {
        return Pager(PagingConfig(pageSize = 10)) { DummyPlacePagingSource(query) }.flow
    }
}