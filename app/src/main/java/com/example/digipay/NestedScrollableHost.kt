
package com.example.digipay

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs

class NestedScrollableHost @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val touchSlop =
        ViewConfiguration.get(context).scaledTouchSlop

    private var initialX = 0f
    private var initialY = 0f

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {

        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {
                initialX = event.x
                initialY = event.y

                parent?.requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_MOVE -> {

                val dx = event.x - initialX
                val dy = event.y - initialY

                if (abs(dx) > touchSlop || abs(dy) > touchSlop) {

                    val gerakanHorizontal = abs(dx) > abs(dy)

                    parent?.requestDisallowInterceptTouchEvent(
                        gerakanHorizontal
                    )
                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }

        return super.onInterceptTouchEvent(event)
    }
}
