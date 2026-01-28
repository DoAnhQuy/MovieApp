package com.example.movieapp.Utils

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * ItemDecoration thêm khoảng cách dọc giữa các item trong RecyclerView
 * @param verticalSpaceHeight pixel height của khoảng cách
 */
class VerticalSpaceItemDecoration(private val verticalSpaceHeight: Int) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        // Thêm khoảng cách bên dưới mỗi item
        outRect.bottom = verticalSpaceHeight
    }
}


