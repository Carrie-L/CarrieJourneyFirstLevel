package com.carrie.carriejourneyfirstlevel.adapter

import android.R.attr.bottom
import android.R.attr.dividerHeight
import android.graphics.Canvas
import android.graphics.Rect
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * @param space px 要dp转px
 */
class SpacingItemDecoration(private val space: Int) : RecyclerView.ItemDecoration() {

    private val TAG: String = "SpacingItemDecoration"

    /**
     * 加间距
     */
    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val index = parent.getChildAdapterPosition(view)
        // 位置 = -1 意味着"这个 view 此刻不对应任何有效数据"(动画中、移除中),任何基于位置的逻辑都不该对它生效。
        if (index != state.itemCount - 1 && index != RecyclerView.NO_POSITION) {
            outRect.bottom = space // 每个item底部留x像素 px
        }
    }

    /**
     * 在item底下画东西，item会盖在上面，画背景、分割线
     */
    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val left = parent.paddingLeft
        val right = parent.width - parent.paddingRight // 难道这个left和right是左右点坐标？也就是下划线的起点和终点？
        // 遍历当前屏幕每个可见Item
        for(i in 0 until parent.childCount){
            val child = parent.getChildAt(i)
                // 在这个item底部那条空隙里画一条线
            val top= child.bottom
            val bottom = top + dividerHeight
//            dividerDrawable.setBounds(left, top, right, bottom)
//            dividerDrawable.draw(c)

        }

    }

    /**
     * 在item上面画东西（盖住item)。画悬浮标签，置顶吸顶header
     */
    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        super.onDrawOver(c, parent, state)
    }
}