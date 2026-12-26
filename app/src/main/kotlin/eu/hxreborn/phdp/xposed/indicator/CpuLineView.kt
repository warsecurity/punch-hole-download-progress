package eu.hxreborn.phdp.xposed.indicator

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import eu.hxreborn.phdp.xposed.hook.IndicatorState

class CpuLineView private constructor(
    context: Context,
    private val host: View,
    private val params: WindowManager.LayoutParams,
) : View(context) {
    private val wm = context.getSystemService(WindowManager::class.java)
    private val main = Handler(Looper.getMainLooper())
    private val paint = Paint()
    private val samples = ArrayDeque<Int>()
    private val dp = resources.displayMetrics.density
    private var proc: Process? = null
    private var failed = false

    private val tick =
        object : Runnable {
            override fun run() {
                refresh()
                main.postDelayed(
                    this,
                    longArrayOf(500L, 1000L, 2000L)[IndicatorState.cpuSpeed.coerceIn(0, 2)],
                )
            }
        }

    private fun refresh() {
        val on = IndicatorState.cpuEnabled
        if (!on) failed = false
        val portrait = resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        val show = on && portrait && host.display?.state == Display.STATE_ON
        visibility = if (show) VISIBLE else GONE
        if (!show) {
            stop()
            return
        }

        val side = if (IndicatorState.cpuLeft) Gravity.LEFT else Gravity.RIGHT
        val g = Gravity.BOTTOM or side
        val w = (IndicatorState.cpuWidth * dp).toInt().coerceAtLeast(1)
        val h = (IndicatorState.cpuLength * dp).toInt().coerceAtLeast(1)
        val y = (IndicatorState.cpuBottom * dp).toInt()
        if (params.gravity != g || params.width != w || params.height != h || params.y != y) {
            params.gravity = g
            params.width = w
            params.height = h
            params.y = y
            runCatching { wm.updateViewLayout(this, params) }
        }
        readLoad()
    }

    private fun readLoad() {
        runCatching {
            val v =
                Class
                    .forName("android.os.SystemProperties")
                    .getMethod("get", String::class.java)
                    .invoke(null, "debug.phdp.load") as String
            v.toIntOrNull()?.let { add(it) }
        }.onFailure { Log.e(TAG, "cannot read CPU load", it) }
    }

    private fun stop() = Unit

    private fun add(v: Int) {
        samples.addFirst(v.coerceIn(0, 100))
        while (samples.size > 400) samples.removeLast()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val step = 4 * dp
        val left = params.gravity and Gravity.HORIZONTAL_GRAVITY_MASK == Gravity.LEFT
        paint.color = 0x9934443A.toInt()
        canvas.drawRect(0f, 0f, w, h, paint)
        samples.forEachIndexed { i, s ->
            val bottom = h - i * step
            if (bottom <= 0f) return
            val t = w * (0.15f + 0.85f * s / 100f)
            paint.color =
                when {
                    s > 85 -> 0xFFFF3B30.toInt()
                    s > 60 -> 0xFFFF9F0A.toInt()
                    s > 30 -> 0xFF2F8CFF.toInt()
                    else -> 0xFF22D63A.toInt()
                }
            val x = if (left) 0f else w - t
            canvas.drawRect(x, bottom - 3 * dp, x + t, bottom, paint)
        }
    }

    fun remove() {
        main.removeCallbacks(tick)
        stop()
        runCatching { wm.removeView(this) }
    }

    companion object {
        private const val TAG = "PHDPCpu"
        private const val SCRIPT =
            "p=0;q=0;while :;do read x a b c d e f g h y </proc/stat;" +
                "t=\$((a+b+c+d+e+f+g+h));i=\$((d+e));" +
                "if [ \$t -gt \$p ];then echo \$((100*((t-p)-(i-q))/(t-p)))||exit;fi;" +
                "p=\$t;q=\$i;sleep 1;done\n"

        fun attach(host: View): CpuLineView? =
            runCatching {
                val type =
                    (host.rootView.layoutParams as? WindowManager.LayoutParams)?.type ?: 2017
                val flags =
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                        WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
                val params =
                    WindowManager.LayoutParams(1, 1, type, flags, PixelFormat.TRANSLUCENT)
                val view = CpuLineView(host.context, host, params)
                view.wm.addView(view, params)
                view.main.post(view.tick)
                view
            }.onFailure { Log.e(TAG, "attach failed", it) }.getOrNull()
    }
}
