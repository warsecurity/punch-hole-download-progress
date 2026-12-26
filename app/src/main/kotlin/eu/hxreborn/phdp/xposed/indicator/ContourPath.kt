package eu.hxreborn.phdp.xposed.indicator

import android.graphics.Path
import android.graphics.RectF

object ContourPath {
    @Suppress("UNUSED_PARAMETER", "LongParameterList")
    fun build(
        cutout: Path,
        screenW: Float,
        cornerR: Float,
        inset: Float,
        scaleX: Float,
        scaleY: Float,
        offX: Float,
        offY: Float,
        leftW: Float,
        leftH: Float,
        rightW: Float,
        rightH: Float,
    ): Path? =
        runCatching {
            buildInternal(
                cutout,
                screenW,
                inset,
                scaleX,
                scaleY,
                offX,
                offY,
                leftW,
                leftH,
                rightW,
                rightH,
            )
        }.getOrNull()

    @Suppress("LongParameterList")
    private fun buildInternal(
        cutout: Path,
        screenW: Float,
        inset: Float,
        scaleX: Float,
        scaleY: Float,
        offX: Float,
        offY: Float,
        leftW: Float,
        leftH: Float,
        rightW: Float,
        rightH: Float,
    ): Path? {
        val b = RectF()
        cutout.computeBounds(b, true)
        if (b.isEmpty) return null

        val cx = b.centerX() + offX
        val halfW = screenW * 0.057f * scaleX + inset
        val top = inset
        val bottom = screenW * 0.066f * scaleY + inset + offY
        val sh = halfW * 0.35f
        val x0 = cx - halfW - sh
        val x1 = cx + halfW + sh
        val reach = halfW + sh

        val lw = leftW.coerceIn(0f, (x0 - inset - 1f).coerceAtLeast(0f))
        val rw = rightW.coerceIn(0f, (screenW - inset - x1 - 1f).coerceAtLeast(0f))

        return Path().apply {
            // Left corner (independent)
            if (lw > 0f && leftH > 0f) {
                moveTo(inset, inset + leftH)
                arcTo(RectF(inset, inset, inset + 2 * lw, inset + 2 * leftH), 180f, 90f)
            } else {
                moveTo(0f, top)
            }
            lineTo(x0, top)

            // Middle drop (unchanged)
            cubicTo(x0 + reach * 0.42f, top, cx - halfW * 0.75f, bottom, cx, bottom)
            cubicTo(cx + halfW * 0.75f, bottom, x1 - reach * 0.42f, top, x1, top)

            // Right corner (independent)
            if (rw > 0f && rightH > 0f) {
                lineTo(screenW - inset - rw, top)
                arcTo(
                    RectF(screenW - inset - 2 * rw, inset, screenW - inset, inset + 2 * rightH),
                    270f,
                    90f,
                )
            } else {
                lineTo(screenW, top)
            }
        }
    }
}
