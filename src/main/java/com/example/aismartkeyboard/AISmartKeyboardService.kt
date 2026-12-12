package com.example.aismartkeyboard

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class AISmartKeyboardService : InputMethodService() {

    private var isBangla = true
    private var isNumpadMode = false
    private var toneGenerator: ToneGenerator? = null

    private val numberColors = listOf(
        "#FF1744", "#FF9100", "#FFEA00", "#00E676", "#00E5FF",
        "#2979FF", "#D500F9", "#FF4081", "#1DE9B6", "#76FF03"
    )

    private val banglaNums = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")
    private val engNums = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    private val banglaRow1 = listOf("ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ")
    private val banglaRow2 = listOf("ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন")
    private val banglaRow3 = listOf("প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ", "স", "হ")

    private val engRow1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
    private val engRow2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
    private val engRow3 = listOf("Z", "X", "C", "V", "B", "N", "M")

    override fun onCreate() {
        super.onCreate()
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        } catch (_: Exception) {
        }
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#090C16"))
            setPadding(10, 12, 10, 16)
        }

        val header = TextView(this).apply {
            text = if (isBangla) "✨ AI Smart Keyboard • বাংলা (অভ্র/জাতীয়) • 3D Neon" else "✨ AI Smart Keyboard • English • 3D Neon"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 10)
        }
        root.addView(header)

        if (isNumpadMode) {
            buildNumpadView(root)
        } else {
            val nums = if (isBangla) banglaNums else engNums
            root.addView(buildKeyRow(nums.mapIndexed { idx, label ->
                makeKeySpec(label, numberColors[idx % numberColors.size], ToneGenerator.TONE_PROP_BEEP)
            }))

            val r1 = if (isBangla) banglaRow1 else engRow1
            val r2 = if (isBangla) banglaRow2 else engRow2
            val r3 = if (isBangla) banglaRow3 else engRow3

            root.addView(buildKeyRow(r1.mapIndexed { idx, label ->
                makeKeySpec(label, numberColors[(idx + 2) % numberColors.size], ToneGenerator.TONE_PROP_BEEP2)
            }))
            root.addView(buildKeyRow(r2.mapIndexed { idx, label ->
                makeKeySpec(label, numberColors[(idx + 5) % numberColors.size], ToneGenerator.TONE_PROP_BEEP2)
            }))
            root.addView(buildKeyRow(r3.mapIndexed { idx, label ->
                makeKeySpec(label, numberColors[(idx + 7) % numberColors.size], ToneGenerator.TONE_PROP_BEEP2)
            }))
        }

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = 10
            layoutParams = lp
        }

        val numBtn = create3DKey("১২৩", "#FF9100", 0.85f) {
            playSmartTone(ToneGenerator.TONE_PROP_PROMPT)
            isNumpadMode = !isNumpadMode
            setInputView(onCreateInputView())
        }

        val langBtn = create3DKey(if (isBangla) "🌐 ENG" else "🌐 বাং", "#00E5FF", 1.0f) {
            playSmartTone(ToneGenerator.TONE_PROP_PROMPT)
            isBangla = !isBangla
            isNumpadMode = false
            setInputView(onCreateInputView())
        }

        val spaceBtn = create3DKey(if (isBangla) "Space • বাংলা" else "Space • English", "#2979FF", 2.4f) {
            playSmartTone(ToneGenerator.TONE_PROP_ACK)
            currentInputConnection?.commitText(" ", 1)
        }

        val delBtn = create3DKey("⌫", "#FF1744", 0.85f) {
            playSmartTone(ToneGenerator.TONE_PROP_NACK)
            currentInputConnection?.deleteSurroundingText(1, 0)
        }

        val enterBtn = create3DKey("↵", "#00E676", 0.95f) {
            playSmartTone(ToneGenerator.TONE_PROP_ACK)
            currentInputConnection?.commitText("\n", 1)
        }

        bottomRow.addView(numBtn)
        bottomRow.addView(langBtn)
        bottomRow.addView(spaceBtn)
        bottomRow.addView(delBtn)
        bottomRow.addView(enterBtn)
        root.addView(bottomRow)

        return root
    }

    private fun buildNumpadView(root: LinearLayout) {
        val nums = if (isBangla) banglaNums else engNums
        val gridRows = listOf(
            listOf(nums[0], nums[1], nums[2], "+"),
            listOf(nums[3], nums[4], nums[5], "-"),
            listOf(nums[6], nums[7], nums[8], "×"),
            listOf("।", nums[9], ".", "÷")
        )
        gridRows.forEachIndexed { rIdx, row ->
            root.addView(buildKeyRow(row.mapIndexed { cIdx, label ->
                makeKeySpec(label, numberColors[(rIdx * 3 + cIdx) % numberColors.size], ToneGenerator.TONE_PROP_BEEP)
            }))
        }
    }

    private data class KeySpec(val label: String, val hexColor: String, val tone: Int)

    private fun makeKeySpec(label: String, hexColor: String, tone: Int) = KeySpec(label, hexColor, tone)

    private fun buildKeyRow(specs: List<KeySpec>): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = 8
            layoutParams = lp
            specs.forEach { spec ->
                addView(create3DKey(spec.label, spec.hexColor, 1f) {
                    playSmartTone(spec.tone)
                    currentInputConnection?.commitText(spec.label, 1)
                })
            }
        }
    }

    private fun create3DKey(label: String, hexColor: String, weight: Float, onClick: () -> Unit): Button {
        val baseColor = Color.parseColor(hexColor)
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 18f
            setColor(Color.parseColor("#141A2E"))
            setStroke(3, baseColor)
        }
        return Button(this).apply {
            text = label
            setTextColor(baseColor)
            textSize = 15f
            background = drawable
            elevation = 10f
            val lp = LinearLayout.LayoutParams(0, 128, weight)
            lp.setMargins(5, 2, 5, 6)
            layoutParams = lp
            setOnClickListener { onClick() }
        }
    }

    private fun playSmartTone(toneType: Int) {
        try {
            toneGenerator?.startTone(toneType, 35)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }
}
