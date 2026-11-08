package com.carrie.carriejourneyfirstlevel.Utils

import android.content.res.Resources
import android.util.TypedValue
import kotlin.math.roundToInt

/**
 * 传dp 转px （int）
 */
val Int.dp: Int
    get() = (this * Resources.getSystem().displayMetrics.density).roundToInt()

/**
 * 传px 转dp
 */
val Float.px: Int
    get() = (this / Resources.getSystem().displayMetrics.density).roundToInt()