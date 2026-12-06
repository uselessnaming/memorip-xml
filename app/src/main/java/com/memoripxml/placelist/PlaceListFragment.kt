package com.memoripxml.placelist

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
            availableWidth = availableWidth,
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
                viewModel.placesPagingFlow.collectLatest { pagingData ->
                    placeAdapter.submitData(pagingData)
                }
            }
        }
    }

    private fun showPlaceDetail(placeId: String) {
        Toast.makeText(requireContext(), "상세 이동: $placeId", Toast.LENGTH_SHORT).show()
    }
}