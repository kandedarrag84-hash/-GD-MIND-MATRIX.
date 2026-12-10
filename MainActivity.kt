package com.gandhidarrag.gdmindmatrix

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 11, 18)
    private val panel = Color.rgb(20, 27, 40)
    private val gold = Color.rgb(231, 189, 98)
    private val pale = Color.rgb(245, 239, 222)
    private val muted = Color.rgb(163, 169, 180)
    private val prefs by lazy { getSharedPreferences("gd_mind_matrix", MODE_PRIVATE) }

    private var currentLevel = 1
    private var coins = 0
    private var hints = 3
    private var solved = 0
    private var bestStreak = 0
    private var streak = 0
    private var secondsLeft = 120
    private var timer: CountDownTimer? = null
    private var answerInput: EditText? = null
    private var timerLabel: TextView? = null
    private var content: LinearLayout? = null
    private var puzzle: Puzzle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentLevel = prefs.getInt("level", 1).coerceIn(1, 500)
        coins = prefs.getInt("coins", 0)
        hints = prefs.getInt("hints", 3)
        solved = prefs.getInt("solved", 0)
        bestStreak = prefs.getInt("best", 0)
        showHome()
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    private fun save() {
        prefs.edit().putInt("level", currentLevel).putInt("coins", coins)
            .putInt("hints", hints).putInt("solved", solved)
            .putInt("best", bestStreak).apply()
    }

    private fun baseScreen(title: String): LinearLayout {
        timer?.cancel()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val header = TextView(this).apply {
            text = title
            textSize = 25f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }
        column.addView(header, matchWrap())
        scroll.addView(column)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        content = column
        setContentView(root)
        return column
    }

    private fun showHome() {
        val c = baseScreen("GD MIND MATRIX")
        addText(c, "مصفوفة العقل • تحدّى ذكاءك", 15f, muted, true)
        addSpacer(c, 18)
        val stats = "المرحلة: $currentLevel / 500     •     العملات: $coins\nالتلميحات: $hints     •     المحلول: $solved"
        addCard(c, stats, 16f)
        addSpacer(c, 16)
        addButton(c, "▶  متابعة اللعب", true) { showGame(currentLevel) }
        addButton(c, "📁  مجلدات المراحل", false) { showFolders() }
        addButton(c, "🏆  الإحصائيات", false) { showStats() }
        addButton(c, "🛒  متجر التلميحات", false) { showShop() }
        addButton(c, "ℹ  حول اللعبة", false) { showAbout() }
        addSpacer(c, 20)
        addText(c, "تصميم وبرمجة غاندي دراج لتقنيات الحاسب\nجميع الحقوق محفوظة © 2026", 12f, muted, true)
    }

    private fun showGame(level: Int) {
        currentLevel = level.coerceIn(1, 500)
        puzzle = PuzzleEngine.create(currentLevel)
        secondsLeft = 120
        val p = puzzle!!
        val c = baseScreen("GD MIND MATRIX")
        addText(c, "المجلد ${(currentLevel - 1) / 5 + 1}  •  المرحلة $currentLevel من 500", 14f, muted, true)
        addSpacer(c, 8)
        addCard(c, "⏱  الوقت المتبقي: 02:00", 17f)
        timerLabel = (c.getChildAt(c.childCount - 1) as? LinearLayout)?.getChildAt(0) as? TextView
        addSpacer(c, 12)
        addCard(c, "نوع اللغز: ${p.category}\n\n${p.question}", 22f)
        addSpacer(c, 16)
        addText(c, "اكتب الإجابة بالأرقام العربية أو الإنجليزية", 14f, muted, true)
        answerInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(pale)
            setHintTextColor(muted)
            hint = "إجابتك هنا"
            setSingleLine(true)
            background = rounded(panel, gold, 12)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        c.addView(answerInput, LinearLayout.LayoutParams(-1, dp(58)))
        addSpacer(c, 10)
        addButton(c, "تحقق من الإجابة", true) { checkAnswer() }
        addButton(c, "💡 تلميح  (متاح: $hints)", false) { showHint() }
        addButton(c, "العودة للرئيسية", false) { showHome() }
        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(120_000, 1000) {
            override fun onTick(millis: Long) {
                secondsLeft = (millis / 1000).toInt()
                timerLabel?.text = "⏱  الوقت المتبقي: ${formatTime(secondsLeft)}"
            }
            override fun onFinish() {
                secondsLeft = 0
                timerLabel?.text = "⏱  انتهى الوقت"
                streak = 0
                Toast.makeText(this@MainActivity, "انتهى الوقت! أعد المحاولة في المرحلة نفسها.", Toast.LENGTH_LONG).show()
                showGame(currentLevel)
            }
        }.start()
    }

    private fun checkAnswer() {
        val entered = PuzzleEngine.normalizeDigits(answerInput?.text?.toString().orEmpty())
        val number = entered.toIntOrNull()
        val p = puzzle ?: return
        if (number == null) {
            Toast.makeText(this, "اكتب إجابة رقمية أولاً.", Toast.LENGTH_SHORT).show()
            return
        }
        if (number == p.answer) {
            timer?.cancel()
            solved++
            coins += 10 + (secondsLeft / 20)
            streak++
            if (streak > bestStreak) bestStreak = streak
            save()
            AlertDialog.Builder(this)
                .setTitle("إجابة صحيحة! ⭐")
                .setMessage("${p.explanation}\n\nربحت عملات. تابع إلى المرحلة التالية؟")
                .setPositiveButton("المرحلة التالية") { _, _ ->
                    currentLevel = (currentLevel + 1).coerceAtMost(500)
                    save()
                    showGame(currentLevel)
                }
                .setNegativeButton("الرئيسية") { _, _ -> showHome() }
                .setCancelable(false)
                .show()
        } else {
            streak = 0
            Toast.makeText(this, "ليست الإجابة الصحيحة، حاول مجدداً.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showHint() {
        val p = puzzle ?: return
        if (hints <= 0) {
            Toast.makeText(this, "لا تملك تلميحات. يمكنك شراء المزيد من المتجر.", Toast.LENGTH_SHORT).show()
            return
        }
        hints--
        save()
        AlertDialog.Builder(this).setTitle("تلميح 💡").setMessage(p.hint)
            .setPositiveButton("حسناً", null).show()
    }

    private fun showFolders() {
        val c = baseScreen("مجلدات المراحل")
        addText(c, "100 مجلد • 5 مراحل في كل مجلد", 14f, muted, true)
        addSpacer(c, 12)
        for (folder in 1..100) {
            val first = (folder - 1) * 5 + 1
            val last = first + 4
            val unlocked = first <= currentLevel
            addButton(c, "📁 المجلد $folder     •     المراحل $first - $last", unlocked) {
                if (unlocked) showFolderLevels(folder)
                else Toast.makeText(this, "أكمل المراحل السابقة لفتح هذا المجلد.", Toast.LENGTH_SHORT).show()
            }
        }
        addButton(c, "رجوع", false) { showHome() }
    }

    private fun showFolderLevels(folder: Int) {
        val c = baseScreen("المجلد $folder")
        val first = (folder - 1) * 5 + 1
        for (level in first..(first + 4)) {
            val open = level <= currentLevel
            addButton(c, "المرحلة $level ${if (level < currentLevel) "✓" else if (open) "▶" else "🔒"}", open) {
                if (open) showGame(level)
            }
        }
        addButton(c, "كل المجلدات", false) { showFolders() }
    }

    private fun showStats() {
        val c = baseScreen("إحصائيات اللاعب")
        addCard(c, "المراحل المنجزة: $solved\nالمرحلة الحالية: $currentLevel\nرصيد العملات: $coins\nالتلميحات المتاحة: $hints\nأفضل سلسلة إجابات: $bestStreak", 18f)
        addButton(c, "رجوع", true) { showHome() }
    }

    private fun showShop() {
        val c = baseScreen("متجر اللعبة")
        addText(c, "استخدم العملات للحصول على تلميحات إضافية.", 15f, muted, true)
        addCard(c, "رصيدك الحالي: $coins عملة", 18f)
        addButton(c, "شراء 3 تلميحات — 30 عملة", true) {
            if (coins >= 30) {
                coins -= 30; hints += 3; save(); showShop()
            } else Toast.makeText(this, "رصيد العملات غير كافٍ.", Toast.LENGTH_SHORT).show()
        }
        addButton(c, "شراء 10 تلميحات — 90 عملة", false) {
            if (coins >= 90) {
                coins -= 90; hints += 10; save(); showShop()
            } else Toast.makeText(this, "رصيد العملات غير كافٍ.", Toast.LENGTH_SHORT).show()
        }
        addButton(c, "رجوع", false) { showHome() }
    }

    private fun showAbout() {
        val c = baseScreen("حول GD MIND MATRIX")
        addCard(c, "لعبة ألغاز وتحديات عقلية باللغة العربية.\n\n500 مرحلة موزعة على 100 مجلد، مع حفظ تلقائي للتقدم، ومؤقت لكل مرحلة، وتلميحات ومتجر عملات.\n\nالإصدار 1.0.0\n\nتصميم وبرمجة غاندي دراج لتقنيات الحاسب\nجميع الحقوق محفوظة © 2026", 16f)
        addButton(c, "رجوع", true) { showHome() }
    }

    private fun addText(parent: LinearLayout, value: String, size: Float, color: Int, centered: Boolean) {
        val t = TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            gravity = if (centered) Gravity.CENTER else Gravity.RIGHT
            if (centered) setTypeface(null, Typeface.BOLD)
            setPadding(dp(4), dp(6), dp(4), dp(6))
        }
        parent.addView(t, matchWrap())
    }

    private fun addCard(parent: LinearLayout, value: String, size: Float) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(panel, gold, 16)
            setPadding(dp(16), dp(18), dp(16), dp(18))
        }
        val t = TextView(this).apply {
            text = value; textSize = size; setTextColor(pale)
            gravity = Gravity.CENTER; setLineSpacing(dp(5).toFloat(), 1f)
            typeface = Typeface.DEFAULT_BOLD
        }
        card.addView(t, matchWrap())
        parent.addView(card, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(8)
        })
    }

    private fun addButton(parent: LinearLayout, value: String, primary: Boolean, action: () -> Unit) {
        val b = Button(this).apply {
            text = value
            textSize = 15f
            isAllCaps = false
            setTextColor(if (primary) Color.rgb(20, 20, 20) else gold)
            background = rounded(if (primary) gold else panel, if (primary) gold else Color.rgb(100, 82, 45), 14)
            setPadding(dp(10), dp(9), dp(10), dp(9))
            setOnClickListener { action() }
        }
        parent.addView(b, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(5); bottomMargin = dp(5)
        })
    }

    private fun addSpacer(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun rounded(color: Int, stroke: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color); cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun formatTime(value: Int): String =
        String.format(Locale.US, "%02d:%02d", value / 60, value % 60)
}
