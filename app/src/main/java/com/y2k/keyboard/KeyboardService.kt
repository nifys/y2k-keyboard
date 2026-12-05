package com.y2k.keyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

class KeyboardService : InputMethodService() {

    private var isShift = false
    private var isSymbols = false
    private var keyboardView: LinearLayout? = null

    private val rowsLower = listOf(
        "q w e r t y u i o p",
        "a s d f g h j k l",
        "⇧ z x c v b n m ⌫"
    )
    private val rowsSymbols = listOf(
        "1 2 3 4 5 6 7 8 9 0",
        "@ # $ _ & - + ( ) /",
        "⇧ * \" ' : ; ! ? ⌫"
    )

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0014"))
            setPadding(8, 8, 8, 8)
        }
        keyboardView = root
        buildRows(root)
        return root
    }

    private fun buildRows(root: LinearLayout) {
        root.removeAllViews()
        val rows = if (isSymbols) rowsSymbols else rowsLower
        rows.forEach { row ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
            }
            row.split(" ").forEach { key -> rowLayout.addView(makeKey(key)) }
            root.addView(rowLayout)
        }
        root.addView(makeBottomRow())
    }

    private fun makeKey(label: String): Button {
        val displayLabel =
            if (isShift && label.length == 1 && label[0].isLetter()) label.uppercase() else label

        return Button(this).apply {
            text = displayLabel
            textSize = 18f
            setTextColor(Color.parseColor("#00FFFF"))
            setBackgroundResource(R.drawable.key_background)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).also {
                it.setMargins(4, 4, 4, 4)
            }
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN ->
                        v.animate().scaleX(0.85f).scaleY(0.85f).setDuration(80).start()
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                }
                false
            }
            setOnClickListener { handleKey(label) }
        }
    }

    private fun makeBottomRow(): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        row.addView(makeKey(if (isSymbols) "ABC" else "?123").apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.5f)
        })
        row.addView(makeKey("space").apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 4f)
        })
        row.addView(makeKey("↵").apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.5f)
        })
        return row
    }

    private fun handleKey(label: String) {
        val ic = currentInputConnection ?: return
        when (label) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "⇧" -> { isShift = !isShift; refresh() }
            "?123" -> { isSymbols = true; refresh() }
            "ABC" -> { isSymbols = false; refresh() }
            "space" -> ic.commitText(" ", 1)
            "↵" -> ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            else -> {
                val toCommit = if (isShift && label.length == 1) label.uppercase() else label
                ic.commitText(toCommit, 1)
                if (isShift) { isShift = false; refresh() }
            }
        }
    }

    private fun refresh() {
        keyboardView?.let { buildRows(it) }
    }
}
