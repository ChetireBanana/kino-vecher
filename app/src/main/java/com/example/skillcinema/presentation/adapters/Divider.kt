package com.example.skillcinema.presentation.adapters

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class Divider(
    private val rightDivider: Int = 0,
    private val bottomDivider: Int = 0,
    private val rightFooter: Int = 0,
    private val bottomFooter: Int = 0,
) : RecyclerView.ItemDecoration() {


    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {

        parent.adapter?.let {
            outRect.right =
                when (parent.getChildAdapterPosition(view)) {
                            RecyclerView.NO_POSITION,
                            it.itemCount - 1 -> rightFooter
                            else -> rightDivider
        }
            outRect.bottom = bottomDivider
                when (parent.getChildAdapterPosition(view)) {
                RecyclerView.NO_POSITION,
                            it.itemCount - 1 -> bottomFooter
                            else -> bottomDivider
            }
        }
    }
}
