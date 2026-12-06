package com.memoripxml.placelist

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.memoripxml.R
import com.memoripxml.databinding.FragmentPlaceListBinding
import com.memoripxml.placelist.adapter.PlacePagingAdapter
import com.memoripxml.placelist.util.GridSpacingItemDecoration
import com.memoripxml.placelist.util.adaptiveSpanCount
import kotlinx.coroutines.launch

class PlaceListFragment : Fragment() {
    private var _binding: FragmentPlaceListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlaceListViewModel by viewModels { PlaceListViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPlaceListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val placeAdapter = PlacePagingAdapter(onItemClick = ::showPlaceDetail)
        setUpRecyclerView(placeAdapter)
        setUpSearch()
        setUpRefreshAndRetry(placeAdapter)
        collectPlaces(placeAdapter)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    private fun setUpRecyclerView(placeAdapter: PlacePagingAdapter) {
        val halfSpacing = resources.getDimensionPixelSize(R.dimen.place_grid_half_spacing)
        val availableWidth = resources.displayMetrics.widthPixels - 2 * resources.getDimensionPixelSize(R.dimen.app_horizontal_padding)
        val spanCount = adaptiveSpanCount(
            availableWidthPx = availableWidth,
            minCellWidthPx = resources.getDimensionPixelSize(R.dimen.place_grid_min_cell_width),
            spacingPx = halfSpacing * 2
        )

        binding.rcvPlaceRecyclerView.apply {
            layoutManager = StaggeredGridLayoutManager(spanCount, StaggeredGridLayoutManager.VERTICAL)
            addItemDecoration(GridSpacingItemDecoration(halfSpacing))
            adapter = placeAdapter
        }
    }
    private fun collectPlaces(placeAdapter: PlacePagingAdapter) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.placesPagingFlow.collectLatest { placeAdapter.submitData(it) }
                }
                launch {
                    placeAdapter.loadStateFlow.collect { renderLoadState(it, placeAdapter.itemCount) }
                }
            }
        }
    }
    private fun renderLoadState(loadState: CombinedLoadStates, itemCount: Int) {
        val refresh = loadState.refresh
        val isListEmpty = itemCount == 0

        binding.apply {
            initialProgress.isVisible = isListEmpty && refresh is LoadState.Loading
            llErrorContainer.isVisible = isListEmpty && refresh is LoadState.Error
            tvEmptyText.isVisible = isListEmpty && refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached

            srSwipeRefresh.isRefreshing = !isListEmpty && refresh is LoadState.Loading

            if (refresh is LoadState.Error) {
                tvErrorMessage.text = refresh.error.localizedMessage
                    ?: getString(R.string.error_full_screen_error_default_message)
            }
        }
    }
    private fun showPlaceDetail(placeId: String) {
        Toast.makeText(requireContext(), "상세 이동: $placeId", Toast.LENGTH_SHORT).show()
    }
    private fun setUpSearch() {
        binding.etSearchEditText.doAfterTextChanged { text ->
            viewModel.onQueryChange(text?.toString().orEmpty())
        }
    }
    private fun setUpRefreshAndRetry(placeAdapter: PlacePagingAdapter) {
        binding.srSwipeRefresh.apply {
            setColorSchemeResources(R.color.memorip_primary)
            setProgressBackgroundColorSchemeResource(R.color.memorip_background)
            setOnRefreshListener { placeAdapter.refresh() }
        }
        binding.mbRetryButton.setOnClickListener { placeAdapter.retry() }
    }
}