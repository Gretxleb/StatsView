package ru.netology.statsview

import android.content.Context

object AndroidUtils {
    fun dp(context: Context, dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
}
