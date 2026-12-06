package com.memoripxml.placelist.util

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class GridSpacingItemDecoration(private val halfSpacingPx: Int): RecyclerView.ItemDecoration {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        outRect.set(halfSpacingPx, halfSpacingPx, halfSpacingPx, halfSpacingPx)
    }
}

fun adaptiveSpanCount(availableWidthPx: Int, minCellWidthPx: Int, spacingPx: Int): Int {
    return maxOf((availableWidthPx + spacingPx) / (minCellWidthPx + spacingPx), 1)
}