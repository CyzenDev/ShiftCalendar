package cyzen.shiftcalendar.utils


/**
 * 法定节假日数组，名称和天数，一共`13天`
 */
val statutoryHolidays =
    arrayOf("元旦" to 1, "除夕" to 1, "春节" to 3, "清明" to 1, "劳动节" to 2, "端午" to 1, "国庆节" to 3, "中秋" to 1)

/**
 * 获取法定节假日的天数，也可以判断是不是法定节假日
 * @return 天数，`0`不是法定节假日
 */
fun getStatutoryHolidayDays(traditionFestival: String, gregorianFestival: String): Int {
    for (i in statutoryHolidays.indices) {
        val item = statutoryHolidays[i]
        if (item.first == traditionFestival || item.first == gregorianFestival) return item.second
    }
    return 0
}


/**
 * 一天的毫秒数
 */
const val dayInMillis: Long = 86400000L

/**
 * 三班倒
 */
private object Three {
    /**
     * 甲组基准日期：2025年8月6日（第一个早班）
     */
    const val baseTimeA: Long = 1754409600000L

    /**
     * 乙组基准日期：2025年8月4日（第一个早班）
     */
    const val baseTimeB: Long = 1754236800000L

    /**
     * 丙组基准日期：2025年8月2日（第一个早班）
     */
    const val baseTimeC: Long = 1754064000000L

    /**
     * 丁组基准日期：2025年8月8日（第一个早班）
     */
    const val baseTimeD: Long = 1754582400000L
}

/**
 * 两班倒
 */
private object Two {
    /**
     * 一班基准日期：2025年9月4日（第一个早班）
     */
    const val baseTimeA: Long = 1756915200000L

    /**
     * 二班基准日期：2025年9月3日（第一个早班）
     */
    const val baseTimeB: Long = 1756828800000L

    /**
     * 三班基准日期：2025年9月2日（第一个早班）
     */
    const val baseTimeC: Long = 1756742400000L

    /**
     * 四班基准日期：2025年9月1日（第一个早班）
     */
    const val baseTimeD: Long = 1756656000000L
}

private val baseTimeThree = listOf(Three.baseTimeA, Three.baseTimeB, Three.baseTimeC, Three.baseTimeD)
private val baseTimeTwo = listOf(Two.baseTimeA, Two.baseTimeB, Two.baseTimeC, Two.baseTimeD)


/**
 * 排序方式
 */
var sortMethod = 1

/**
 * 倒班类型
 */
var shiftType = 1

/**
 * 班组名称类型
 */
var nameType = 1

/**
 * 晚班计算方式
 */
var nightMethod = 1


/**
 * 获取班组名称
 * @param which 哪个班组
 */
fun getClassName(which: Int): String {
    val name = when (which) {
        1 -> if (nameType == 1) "甲" else "一"
        2 -> if (nameType == 1) "乙" else "二"
        3 -> if (nameType == 1) "丙" else "三"
        else -> if (nameType == 1) "丁" else "四"
    }
    return "${name}${if (shiftType == 1) "组" else "班"}"
}

/**
 * 获取班组基准时间和名称
 * @param which 哪个班组
 */
fun getBaseTimeAndNamePair(which: Int): Pair<Long, String> {
    val time = if (shiftType == 1)
        baseTimeThree[which - 1]
    else baseTimeTwo[which - 1]

    return time to getClassName(which)
}

/**
 * 获取班组基准时间
 * @param which 哪个班组
 */
fun getBaseTime(which: Int): Long =
    if (shiftType == 1)
        baseTimeThree[which - 1]
    else baseTimeTwo[which - 1]


/**
 * 计算排班，同时返回描述和类型
 * @return `1`早班 `2`中班 `3`晚班 `4`休息
 */
fun calcWorkShift(targetTimeInMillis: Long, pair: Pair<Long, String>): Pair<String, Int> {
//    val daysBetween = TimeUnit.MILLISECONDS.toDays(targetTimeInMillis - pair.first)
    val daysBetween = (targetTimeInMillis - pair.first) / dayInMillis
    if (shiftType == 1) {
        val cycleDay = ((daysBetween % 8) + 8) % 8
        return if (cycleDay == 0L || cycleDay == 1L) {
            "${pair.second}早班" to 1
        } else if (cycleDay == 2L || cycleDay == 3L) {
            "${pair.second}中班" to 2
        } else if ((nightMethod == 1 && cycleDay == 7L) || (nightMethod == 2 && cycleDay == 5L) || cycleDay == 6L) {
            "${pair.second}晚班" to if (nightMethod == 1) 0 else 3
        } else
            "${pair.second}休息" to 4
    } else {
        val cycleDay = ((daysBetween % 4) + 4) % 4
        return if (cycleDay == 0L) {
            "${pair.second}早班" to 1
        } else if (cycleDay == 1L) {
            "${pair.second}晚班" to 3
        } else
            "${pair.second}休息" to 4
    }
}

/**
 * 计算上哪个班，只返回类型[Int]
 * @return `1`早班 `2`中班 `3`晚班 `4`休息
 */
fun calcWorkShiftType(targetTimeInMillis: Long, baseTimeInMillis: Long): Int {
    val daysBetween = (targetTimeInMillis - baseTimeInMillis) / dayInMillis
    if (shiftType == 1) {
        val cycleDay = ((daysBetween % 8) + 8) % 8
        return if (cycleDay == 0L || cycleDay == 1L) 1
        else if (cycleDay == 2L || cycleDay == 3L) 2
        else if ((nightMethod == 1 && cycleDay == 7L) || (nightMethod == 2 && cycleDay == 5L) || cycleDay == 6L) 3
        else 4
    } else {
        val cycleDay = ((daysBetween % 4) + 4) % 4
        return if (cycleDay == 0L) 1 else if (cycleDay == 1L) 3 else 4
    }
}