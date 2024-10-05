package com.example.skillcinema.presentation.homepage

import android.graphics.Canvas
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Divider(
    private val rightDivider: Int = 0,
    private val bottomDivider: Int = 0,
    private val footer: Int = 0,
) : RecyclerView.ItemDecoration() {


    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {

        parent.adapter?.let {
            outRect.right = when (parent.getChildAdapterPosition(view)) {
                            RecyclerView.NO_POSITION,
                            it.itemCount - 1 -> footer
                            else -> rightDivider
        }
            outRect.bottom = when (parent.getChildAdapterPosition(view)) {
                RecyclerView.NO_POSITION,
                            it.itemCount - 1 -> footer
                            else -> bottomDivider
            }
        }
    }
}
