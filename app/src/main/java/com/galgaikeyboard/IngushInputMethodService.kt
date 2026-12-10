package com.galgaikeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.view.KeyEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class IngushInputMethodService : InputMethodService() {
    private var ingush = true
    private var upper = false
    private lateinit var root: LinearLayout

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(6), dp(4), dp(6))
            setBackgroundColor(Color.rgb(226, 232, 240))
        }
        renderKeyboard()
        return root
    }

    private fun renderKeyboard() {
        root.removeAllViews()
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val language = key(if (ingush) "ГӀАЛГӀАЙ" else "РУССКИЙ", 12) {
            ingush = !ingush
            renderKeyboard()
        }
        header.addView(language, weightParams(1f))
        header.addView(key("⇧", 18) { upper = !upper; renderKeyboard() }, weightParams(.45f))
        header.addView(key("⌫", 18) { currentInputConnection?.deleteSurroundingText(1, 0) }, weightParams(.45f))
        root.addView(header, rowParams())

        val rows = if (ingush) {
            listOf(
                listOf("Й", "Ц", "У", "К", "Е", "Н", "Г", "Ш", "Щ", "З", "Х"),
                listOf("Ф", "Ӏ", "В", "А", "П", "Р", "О", "Л", "Д", "Ж", "Э"),
                listOf("Я", "Ч", "С", "М", "И", "Т", "Ь", "Б", "Ю")
            )
        } else {
            listOf(
                listOf("Й", "Ц", "У", "К", "Е", "Н", "Г", "Ш", "Щ", "З", "Х"),
                listOf("Ф", "Ы", "В", "А", "П", "Р", "О", "Л", "Д", "Ж", "Э"),
                listOf("Я", "Ч", "С", "М", "И", "Т", "Ь", "Б", "Ю")
            )
        }
        rows.forEach { letters ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            letters.forEach { letter ->
                val shown = if (upper) letter else letter.lowercase()
                val variants = variantsFor(letter)
                val b = key(shown, 18) { commit(shown) }
                if (variants.isNotEmpty()) {
                    b.setOnLongClickListener {
                        val options = variants.map { if (upper) it else it.lowercase() }.toTypedArray()
                        android.app.AlertDialog.Builder(this)
                            .setTitle("Выберите букву")
                            .setItems(options) { _, which -> commit(options[which]) }
                            .show()
                        true
                    }
                }
                row.addView(b, weightParams(1f))
            }
            root.addView(row, rowParams())
        }

        val extra = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val extras = if (ingush) listOf("Аь", "ГӀ", "Кх", "Къ", "Хь", "ЧӀ") else listOf("Ё", "Ъ", "Ь")
        extras.forEach { s -> extra.addView(key(if (upper) s else s.lowercase(), 14) { commit(if (upper) s else s.lowercase()) }, weightParams(1f)) }
        root.addView(extra, rowParams())

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key("?123", 14) { commit("?") }, weightParams(.8f))
        bottom.addView(key(",", 18) { commit(",") }, weightParams(.5f))
        bottom.addView(key("Рус/Инг", 12) { ingush = !ingush; renderKeyboard() }, weightParams(1f))
        bottom.addView(key("Пробел", 14) { commit(" ") }, weightParams(2.8f))
        bottom.addView(key(".", 18) { commit(".") }, weightParams(.5f))
        bottom.addView(key("↵", 18) {
            val ic = currentInputConnection
            ic?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }, weightParams(.8f))
        root.addView(bottom, rowParams())
    }

    private fun variantsFor(letter: String): List<String> = when (letter) {
        "А" -> listOf("Аь")
        "Ч" -> listOf("ЧӀ")
        "Г" -> listOf("ГӀ")
        "К" -> listOf("Кх", "Къ", "КӀ")
        "Х" -> listOf("Хь")
        else -> emptyList()
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun key(label: String, size: Int, action: () -> Unit): Button = Button(this).apply {
        text = label
        textSize = size.toFloat()
        isAllCaps = false
        typeface = Typeface.DEFAULT
        setTextColor(Color.rgb(25, 35, 50))
        background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = dp(7).toFloat()
            setStroke(dp(1), Color.rgb(205, 215, 225))
        }
        minHeight = dp(46)
        minimumHeight = dp(46)
        setPadding(dp(1), 0, dp(1), 0)
        setOnClickListener { action() }
    }

    private fun rowParams() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(4)
    }

    private fun weightParams(weight: Float) = LinearLayout.LayoutParams(0, dp(48), weight).apply {
        marginStart = dp(2); marginEnd = dp(2)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
