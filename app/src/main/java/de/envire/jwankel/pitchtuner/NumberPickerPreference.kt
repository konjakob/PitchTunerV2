package de.envire.jwankel.pitchtuner

import android.content.Context
import android.content.res.TypedArray
import android.preference.DialogPreference
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.NumberPicker

/**
 * A [android.preference.Preference] that displays a number picker as a dialog.
 */
@Suppress("DEPRECATION") // android.preference.* is deprecated, kept for drop-in compatibility
class NumberPickerPreference : DialogPreference {

    companion object {
        // allowed range
        const val MAX_VALUE = 50
        const val MIN_VALUE = 1
        // enable or disable the 'circular behavior'
        const val WRAP_SELECTOR_WHEEL = true
    }

    private lateinit var picker: NumberPicker

    var value: Int = 0
        set(newValue) {
            field = newValue
            persistInt(newValue)
        }

    // Two explicit constructors (instead of @JvmOverloads with defStyleAttr = 0),
    // so that DialogPreference keeps applying its default dialogPreferenceStyle.
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
            super(context, attrs, defStyleAttr)

    override fun onCreateDialogView(): View {
        val layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { gravity = Gravity.CENTER }

        picker = NumberPicker(context).apply { this.layoutParams = layoutParams }

        return FrameLayout(context).apply { addView(picker) }
    }

    override fun onBindDialogView(view: View) {
        super.onBindDialogView(view)
        picker.minValue = MIN_VALUE
        picker.maxValue = MAX_VALUE
        picker.wrapSelectorWheel = WRAP_SELECTOR_WHEEL
        picker.value = value
    }

    override fun onDialogClosed(positiveResult: Boolean) {
        if (positiveResult) {
            picker.clearFocus()
            val newValue = picker.value
            if (callChangeListener(newValue)) {
                value = newValue
            }
        }
    }

    override fun onGetDefaultValue(a: TypedArray, index: Int): Any =
        a.getInt(index, MIN_VALUE)

    override fun onSetInitialValue(restorePersistedValue: Boolean, defaultValue: Any?) {
        value = if (restorePersistedValue) {
            getPersistedInt(MIN_VALUE)
        } else {
            (defaultValue as? Int) ?: MIN_VALUE
        }
    }
}
