package com.task.tasktec.presentation.components

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import com.task.tasktec.R

class CustomTextSwitch @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val trackBackground: View
    private val tvOn: TextView
    private val tvOff: TextView
    private val switchWidget: SwitchCompat

    private var trackOnColor: Int = 0
    private var trackOffColor: Int = 0

    var isChecked: Boolean
        get() = switchWidget.isChecked
        set(value) {
            switchWidget.isChecked = value
            updateUi(value)
        }

    private var onCheckedChangeListener: ((Boolean) -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.layout_custom_text_switch, this, true)

        trackBackground = findViewById(R.id.trackBackground)
        tvOn = findViewById(R.id.tvOn)
        tvOff = findViewById(R.id.tvOff)
        switchWidget = findViewById(R.id.switchWidget)

        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.CustomTextSwitch)

            val textOn = typedArray.getString(R.styleable.CustomTextSwitch_textOn)
            val textOff = typedArray.getString(R.styleable.CustomTextSwitch_textOff)
            trackOnColor = typedArray.getColor(
                R.styleable.CustomTextSwitch_trackOnColor,
                ContextCompat.getColor(context, R.color.header_red)
            )
            trackOffColor = typedArray.getColor(
                R.styleable.CustomTextSwitch_trackOffColor,
                ContextCompat.getColor(context, android.R.color.darker_gray)
            )
            val isSwitchOn = typedArray.getBoolean(R.styleable.CustomTextSwitch_isSwitchOn, false)

            tvOn.text = textOn ?: context.getString(R.string.enabled)
            tvOff.text = textOff ?: context.getString(R.string.disabled)

            isChecked = isSwitchOn
            
            typedArray.recycle()
        }

        setupListeners()
        updateUi(isChecked)
    }

    private fun setupListeners() {
        switchWidget.setOnCheckedChangeListener { _, isChecked ->
            updateUi(isChecked)
            onCheckedChangeListener?.invoke(isChecked)
        }
    }

    private fun updateUi(isChecked: Boolean) {
        if (isChecked) {
            trackBackground.backgroundTintList = ColorStateList.valueOf(trackOnColor)
            tvOn.visibility = View.VISIBLE
            tvOff.visibility = View.INVISIBLE
        } else {
            trackBackground.backgroundTintList = ColorStateList.valueOf(trackOffColor)
            tvOn.visibility = View.INVISIBLE
            tvOff.visibility = View.VISIBLE
        }
    }

    fun setOnCheckedChangeListener(listener: (Boolean) -> Unit) {
        onCheckedChangeListener = listener
    }
}
