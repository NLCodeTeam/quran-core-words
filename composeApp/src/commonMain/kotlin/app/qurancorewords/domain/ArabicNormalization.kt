package app.qurancorewords.domain

private val arabicMarks = setOf(
    'ً'..'ْ',
    'ٓ',
    'ٔ'..'۟',
    'ٰ',
    'ـ',
    'ۖ'..'ۭ',
)

fun normalizeArabic(value: String): String = buildString(value.length) {
    value.filterNot { it in arabicMarks }.forEach { char ->
        append(
            when (char) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ى' -> 'ي'
                else -> char
            }
        )
    }
}.filter { !it.isWhitespace() }
