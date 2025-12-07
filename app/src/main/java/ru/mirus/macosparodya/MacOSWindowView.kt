package ru.mirus.macosparodya

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

@SuppressLint("ClickableViewAccessibility")
class MacOSWindowView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var dX = 0f
    private var dY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f

    // UI Components
    private val header: View
    private val contentContainer: FrameLayout
    private val resizeHandle: View
    private val btnClose: View
    private val btnMinimize: View
    private val btnMaximize: View
    private val title: TextView

    init {
        LayoutInflater.from(context).inflate(R.layout.view_macos_window, this, true)

        header = findViewById(R.id.window_header)
        contentContainer = findViewById(R.id.window_content_container)
        resizeHandle = findViewById(R.id.resize_handle)
        btnClose = findViewById(R.id.btn_close)
        btnMinimize = findViewById(R.id.btn_minimize)
        btnMaximize = findViewById(R.id.btn_maximize)
        title = findViewById(R.id.window_title)

        setupDragLogic()
        setupResizeLogic()
        setupButtons()
    }

    fun setTitle(text: String) {
        title.text = text
    }

    fun setContentLayout(layoutResId: Int): View {
        return LayoutInflater.from(context).inflate(layoutResId, contentContainer, true)
    }

    private fun setupButtons() {
        // Поднять окно наверх при клике
        this.setOnClickListener { bringToFront() }
        header.setOnClickListener { bringToFront() }

        btnClose.setOnClickListener {
            (parent as? ViewGroup)?.removeView(this)
        }

        btnMinimize.setOnClickListener {
            visibility = View.GONE
        }

        // Простая реализация Maximize (на весь экран родителя)
        var isMaximized = false
        var prevParams: ViewGroup.LayoutParams? = null

        btnMaximize.setOnClickListener {
            if (!isMaximized) {
                prevParams = layoutParams
                val params = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                layoutParams = params
            } else {
                if (prevParams != null) {
                    layoutParams = prevParams
                }
            }
            isMaximized = !isMaximized
        }
    }

    private fun setupDragLogic() {
        header.setOnTouchListener { view, event ->
            bringToFront() // Поднимаем при начале драга
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dX = this.x - event.rawX
                    dY = this.y - event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    this.animate()
                        .x(event.rawX + dX)
                        .y(event.rawY + dY)
                        .setDuration(0)
                        .start()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupResizeLogic() {
        resizeHandle.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchX = event.rawX
                    lastTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val deltaX = event.rawX - lastTouchX
                    val deltaY = event.rawY - lastTouchY

                    val newWidth = (this.width + deltaX).toInt().coerceAtLeast(300)
                    val newHeight = (this.height + deltaY).toInt().coerceAtLeast(200)

                    val params = this.layoutParams
                    params.width = newWidth
                    params.height = newHeight
                    this.layoutParams = params

                    lastTouchX = event.rawX
                    lastTouchY = event.rawY
                    true
                }
                else -> false
            }
        }
    }
}