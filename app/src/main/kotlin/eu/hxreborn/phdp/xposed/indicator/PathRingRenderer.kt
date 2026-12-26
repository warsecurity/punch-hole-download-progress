package eu.hxreborn.phdp.xposed.indicator

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF

class PathRingRenderer : RingRenderer {
    private val ringPath = Path()
    private val ringMeasure = PathMeasure()
    private val segment = Path()
    private var ringLength = 0f
    private val lastBounds = RectF()
    private val highlightPaint = Paint()
    private var customPath: Path? = null

    fun setCustomPath(path: Path?) {
        customPath = path
        lastBounds.setEmpty()
        if (path != null) {
            ringPath.set(path)
            ringMeasure.setPath(ringPath, false)
            ringLength = ringMeasure.length
        }
    }

    override fun updateBounds(bounds: RectF) {
        if (customPath != null) return
        if (bounds == lastBounds) return
        lastBounds.set(bounds)
        buildCapsulePath(bounds)
        ringMeasure.setPath(ringPath, false)
        ringLength = ringMeasure.length
    }

    // Build capsule path starting at top center so progress begins at distance 0
    private fun buildCapsulePath(bounds: RectF) {
        ringPath.reset()
        val r = minOf(bounds.width(), bounds.height()) / 2f
        val cx = bounds.centerX()

        ringPath.moveTo(cx, bounds.top)

        if (bounds.width() >= bounds.height()) {
            // Horizontal capsule
            ringPath.lineTo(bounds.right - r, bounds.top)
            ringPath.arcTo(
                bounds.right - 2 * r,
                bounds.top,
                bounds.right,
                bounds.bottom,
                -90f,
                180f,
                false,
            )
            ringPath.lineTo(bounds.left + r, bounds.bottom)
            ringPath.arcTo(
                bounds.left,
                bounds.top,
                bounds.left + 2 * r,
                bounds.bottom,
                90f,
                180f,
                false,
            )
        } else {
            // Vertical capsule
            ringPath.arcTo(
                bounds.left,
                bounds.top,
                bounds.right,
                bounds.top + 2 * r,
                -90f,
                90f,
                false,
            )
            ringPath.lineTo(bounds.right, bounds.bottom - r)
            ringPath.arcTo(
                bounds.left,
                bounds.bottom - 2 * r,
                bounds.right,
                bounds.bottom,
                0f,
                180f,
                false,
            )
            ringPath.lineTo(bounds.left, bounds.top + r)
            ringPath.arcTo(
                bounds.left,
                bounds.top,
                bounds.right,
                bounds.top + 2 * r,
                180f,
                90f,
                false,
            )
        }

        ringPath.close()
    }

    private val sweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun drawSweep(
        canvas: Canvas,
        fillFraction: Float,
        phase: Float,
        clockwise: Boolean,
        color: Int,
        base: Paint,
    ) {
        if (ringLength == 0f) return
        val fillLen = fillFraction.coerceIn(0f, 1f) * ringLength
        if (fillLen <= 0f) return
        val sweepLen = ringLength * 0.18f
        val tail = phase * (fillLen + sweepLen) - sweepLen
        val baseAlpha = base.alpha / 255f
        val n = 14
        sweepPaint.strokeWidth = base.strokeWidth
        sweepPaint.strokeCap = Paint.Cap.BUTT
        sweepPaint.color = color
        for (i in 0 until n) {
            val s0 = (tail + sweepLen * i / n).coerceIn(0f, fillLen)
            val s1 = (tail + sweepLen * (i + 1) / n).coerceIn(0f, fillLen)
            if (s1 - s0 < 0.5f) continue
            val env = kotlin.math.sin(Math.PI * (i + 0.5) / n).toFloat()
            sweepPaint.alpha = ((color ushr 24) * env * baseAlpha).toInt().coerceIn(0, 255)
            segment.reset()
            if (clockwise) {
                ringMeasure.getSegment(s0, s1, segment, true)
            } else {
                ringMeasure.getSegment(ringLength - s1, ringLength - s0, segment, true)
            }
            canvas.drawPath(segment, sweepPaint)
        }
    }

    override fun drawFullRing(
        canvas: Canvas,
        paint: Paint,
    ) {
        if (ringLength == 0f) return
        canvas.drawPath(ringPath, paint)
    }

    override fun drawProgress(
        canvas: Canvas,
        sweepFraction: Float,
        clockwise: Boolean,
        paint: Paint,
    ) {
        if (ringLength == 0f) return
        if (sweepFraction >= 1f) {
            drawFullRing(canvas, paint)
            return
        }
        val sweep = sweepFraction.coerceIn(0f, 1f) * ringLength
        segment.reset()
        if (clockwise) {
            ringMeasure.getSegment(0f, sweep, segment, true)
        } else {
            ringMeasure.getSegment(ringLength - sweep, ringLength, segment, true)
        }
        canvas.drawPath(segment, paint)
    }

    override fun drawSegmented(
        canvas: Canvas,
        segments: Int,
        gapDeg: Float,
        arcDeg: Float,
        highlight: Int,
        basePaint: Paint,
        shinePaint: Paint,
        alpha: Float,
    ) {
        if (ringLength == 0f) return
        val totalDeg = segments * (arcDeg + gapDeg)
        val gapLen = ringLength * (gapDeg / totalDeg)
        val segLen = ringLength * (arcDeg / totalDeg)

        for (i in 0 until segments) {
            val paint =
                if (i == highlight || i == highlight - 1) {
                    highlightPaint.apply {
                        set(shinePaint)
                        this.alpha = (255 * alpha).toInt()
                    }
                } else {
                    basePaint
                }
            val segStart = i * (segLen + gapLen)
            segment.reset()
            ringMeasure.getSegment(segStart, segStart + segLen, segment, true)
            canvas.drawPath(segment, paint)
        }
    }
}
