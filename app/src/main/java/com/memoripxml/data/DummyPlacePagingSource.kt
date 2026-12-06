package com.memoripxml.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class DummyPlacePagingSource(
    private val query: String?
): PagingSource<Int, PlaceListItem>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PlaceListItem> {
        delay(500.milliseconds)

        if (failNextLoad) {
            failNextLoad = false
            return LoadResult.Error(IllegalStateException("더미 에러: 서버에 연결할 수 없습니다."))
        }

        val filtered = DUMMY_PLACES.filter {
            query.isNullOrBlank() || it.title.contains(query) || it.address.contains(query)
        }
        val start = params.key ?: 0
        val page = filtered.drop(start).take(params.loadSize)
        val next = start + page.size
        return LoadResult.Page(
            data = page,
            prevKey = null,
            nextKey = if (next >= filtered.size) null else next
        )
    }

    override fun getRefreshKey(state: PagingState<Int, PlaceListItem>): Int? = null


    companion object {
        var failNextLoad = true
        private val ratios = listOf(0.75f, 1f, 1.33f)

        val DUMMY_PLACES: List<PlaceListItem> = (1..60).map { i ->
            val ratio = ratios[i % ratios.size]
            PlaceListItem(
                id = "pace-$i",
                title = if (i % 15 == 0) "" else "더미 장소 $i",
                latitude = 37.5,
                longitude = 127.0,
                imageUrl = "https://picsum.photos/id/${i + 10}/400/${(400 / ratio).toInt()}",
                thumbnailImageRatio = ratio,
                isPublic = true
            )
        }
    }
}