package com.memoripxml.placelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagingData
import com.memoripxml.data.FakePlaceRepository
import com.memoripxml.data.PlaceListRepository
import com.memoripxml.placelist.model.PlaceUiModel
import com.memoripxml.placelist.model.PlaceUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalCoroutinesApi::class)
class PlaceListViewModel(
    placeRepository: PlaceListRepository
): ViewModel() {
    private val _uiState = MutableStateFlow<PlaceUiState>(PlaceUiState())
    val uiState: StateFlow<PlaceUiState> = _uiState.asStateFlow()

    val placesPagingFlow: Flow<PagingData<PlaceUiModel>> = uiState
        .map{ it.query }
        .debounce(QUERY_DEBOUNCE_TIME)
        .distinctUntilChanged()
        .flatMapLatest { query -> placeRepository.getPlaceList(query) }
        .map { pagingData -> pagingData.map { it.toUiModel() } }
        .cachedIn(viewModelScope)

    fun onQueryChange(query: String) {
        _uiState.update{ it.copy(query = query) }
    }

    companion object {
        private const val QUERY_DEBOUNCE_TIME = 300L
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PlaceListViewModel(FakePlaceRepository()) }
        }
    }
}