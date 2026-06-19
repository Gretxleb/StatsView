package ru.netology.statsview

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import kotlin.math.min
import kotlin.random.Random

class StatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : View(context, attrs, defStyleAttr, defStyleRes) {

    private var lineWidth = AndroidUtils.dp(context, 5).toFloat()
    private var colors = emptyList<Int>()

    init {
        context.withStyledAttributes(attrs, R.styleable.StatsView) {
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth)
            val colorsResId = getResourceId(R.styleable.StatsView_colors, 0)
            colors = if (colorsResId != 0) {
                resources.getIntArray(colorsResId).toList()
            } else {
                emptyList()
            }
        }
    }

    var data: List<Float> = emptyList()
        set(value) {
            field = value
            update()
        }

    private var progress = 0F
    private var valueAnimator: android.animation.ValueAnimator? = null

    private var center = android.graphics.PointF()
    private var oval = RectF()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = lineWidth
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = lineWidth
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.LTGRAY
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        center = android.graphics.PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - min(w, h) / 2F + lineWidth / 2,
            center.y - min(w, h) / 2F + lineWidth / 2,
            center.x + min(w, h) / 2F - lineWidth / 2,
            center.y + min(w, h) / 2F - lineWidth / 2,
        )
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        if (data.isEmpty()) return

        canvas.drawArc(oval, 0F, 360F, false, emptyPaint)

        var startAngle = -90F
        val sum = data.sum()
        val normalized = if (sum > 0) data.map { it / sum } else data

        normalized.forEachIndexed { index, datum ->
            val angle = datum * 360F * progress
            paint.color = colors.getOrElse(index) { generateRandomColor() }
            canvas.drawArc(oval, startAngle, angle, false, paint)
            startAngle += angle
        }

        if (progress >= 1F) {
            paint.color = colors.getOrElse(0) { generateRandomColor() }
            canvas.drawPoint(center.x, oval.top, paint)
        }
    }

    private fun update() {
        valueAnimator?.let {
            it.removeAllListeners()
            it.cancel()
        }
        progress = 0F

        valueAnimator = android.animation.ValueAnimator.ofFloat(0F, 1F).apply {
            addUpdateListener { anim ->
                progress = anim.animatedValue as Float
                invalidate()
            }
            duration = 1000
            interpolator = android.view.animation.LinearInterpolator()
        }.also {
            it.start()
        }
    }

    private fun generateRandomColor() = Color.argb(
        255,
        Random.nextInt(256),
        Random.nextInt(256),
        Random.nextInt(256)
    )
}
