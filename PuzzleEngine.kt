package com.gandhidarrag.gdmindmatrix

import kotlin.math.sqrt

data class Puzzle(
    val level: Int,
    val category: String,
    val question: String,
    val answer: Int,
    val hint: String,
    val explanation: String
)

object PuzzleEngine {
    fun create(level: Int): Puzzle {
        val n = level.coerceIn(1, 500)
        val seed = n * 7919
        return when ((n - 1) % 5) {
            0 -> {
                val x = 2 + seed % 19
                val a = 3 + (seed / 7) % 18
                val b = 2 * x + a
                Puzzle(n, "معادلات", "أوجد قيمة X:\n2X + $a = $b", x,
                    "انقل العدد $a إلى الطرف الآخر، ثم اقسم الناتج على 2.",
                    "2X = $b - $a = ${2*x}، إذن X = ${2*x} ÷ 2 = $x.")
            }
            1 -> {
                val start = 2 + seed % 25
                val step = 2 + (seed / 11) % 9
                val values = (0..4).map { start + it * step }.joinToString(" ، ")
                Puzzle(n, "متتاليات", "اكتشف العدد التالي:\n$values ، ؟", start + 5 * step,
                    "احسب الفرق بين كل عدد والذي يليه؛ الفرق ثابت.",
                    "الفرق الثابت هو $step، لذلك العدد التالي هو ${start + 5*step}.")
            }
            2 -> {
                val base = 3 + seed % 22
                val shown = (1..4).map { (base + it) * (base + it) }.joinToString(" ، ")
                Puzzle(n, "مربعات", "أكمل نمط المربعات:\n$shown ، ؟",
                    (base + 5) * (base + 5),
                    "هذه مربعات أعداد متتالية؛ الجذر يزداد واحداً كل مرة.",
                    "المربع التالي هو ${base+5} × ${base+5} = ${(base+5)*(base+5)}.")
            }
            3 -> {
                val start = 10 + seed % 40
                val primes = (start..(start + 200)).filter { isPrime(it) }
                val first = primes.firstOrNull() ?: 101
                val next = (first + 1..first + 200).first { isPrime(it) }
                Puzzle(n, "الأعداد الأولية", "اكتشف العدد الأولي التالي بعد $first.", next,
                    "العدد الأولي لا يقبل القسمة إلا على 1 وعلى نفسه.",
                    "العدد الأولي التالي بعد $first هو $next.")
            }
            else -> {
                val a = 1 + seed % 8
                val b = 2 + (seed / 13) % 8
                val c = a + b
                val d = b + c
                val e = c + d
                Puzzle(n, "منطق الأعداد", "أكمل متتالية فيبوناتشي:\n$a ، $b ، $c ، $d ، ؟",
                    d + e,
                    "كل عدد يساوي مجموع العددين السابقين له.",
                    "$c + $d = $e، ثم $d + $e = ${d+e}.")
            }
        }
    }

    fun isPrime(value: Int): Boolean {
        if (value < 2) return false
        if (value == 2) return true
        if (value % 2 == 0) return false
        var divisor = 3
        while (divisor.toLong() * divisor <= value) {
            if (value % divisor == 0) return false
            divisor += 2
        }
        return true
    }

    fun normalizeDigits(value: String): String {
        val map = mapOf(
            '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
            '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
            '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
            '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9'
        )
        return value.trim().map { map[it] ?: it }.joinToString("")
    }
}
