package uz.custom.cal360

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object Calendar360 {
    private val RU_DAYS = arrayOf(
        "понедельник", "вторник", "среда", "четверг", "пятница",
        "суббота", "закверг", "красница", "любота", "воскресенье"
    )
    private val UZ_DAYS = arrayOf(
        "dushanba", "seshanba", "chorshanba", "payshanba", "juma",
        "shanba", "yettanba", "sakkizanba", "to'qqizanba", "yakshanba"
    )

    private val RU_MONTHS_SHORT = arrayOf(
        "янв", "фев", "мар", "апр", "май", "июн",
        "июл", "авг", "сен", "окт", "ноя", "дек"
    )
    private val UZ_MONTHS_SHORT = arrayOf(
        "yan", "fev", "mar", "apr", "may", "iyn",
        "iyl", "avg", "sen", "okt", "noy", "dek"
    )

    private fun epochStartDayIndex(tz: TimeZone): Long {
        val cal = Calendar.getInstance(tz).apply {
            set(2027, Calendar.JANUARY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return floorDiv(cal.timeInMillis + tz.getOffset(cal.timeInMillis), 86_400_000L)
    }

    private fun floorDiv(a: Long, b: Long): Long {
        var r = a / b
        if ((a xor b) < 0 && r * b != a) r--
        return r
    }

    private fun floorMod(a: Long, b: Long): Long = a - floorDiv(a, b) * b

    fun format(nowMillis: Long = System.currentTimeMillis(), compact: Boolean = true): String {
        val tz = TimeZone.getDefault()
        val currentDayIndex = floorDiv(nowMillis + tz.getOffset(nowMillis), 86_400_000L)
        val deltaDays = currentDayIndex - epochStartDayIndex(tz)

        val year = floorDiv(deltaDays, 360L) + 1L
        val dayOfYear = floorMod(deltaDays, 360L).toInt()
        val monthIdx = dayOfYear / 30
        val dayOfMonth = (dayOfYear % 30) + 1
        val weekdayIdx = (dayOfYear % 10)

        val isUz = Locale.getDefault().language.lowercase(Locale.ROOT).startsWith("uz")
        val dayName = if (isUz) UZ_DAYS[weekdayIdx] else RU_DAYS[weekdayIdx]
        val monthName = if (isUz) UZ_MONTHS_SHORT[monthIdx] else RU_MONTHS_SHORT[monthIdx]

        return if (compact) {
            "$dayOfMonth $monthName · $dayName"
        } else {
            if (isUz) "$dayOfMonth $monthName, Yil $year · $dayName"
            else "$dayOfMonth $monthName, Год $year · $dayName"
        }
    }
}
