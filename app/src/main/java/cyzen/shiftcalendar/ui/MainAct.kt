package cyzen.shiftcalendar.ui

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.CalendarView
import cyzen.shiftcalendar.Prefs
import cyzen.shiftcalendar.R
import cyzen.shiftcalendar.dialog.InfoDialog
import cyzen.shiftcalendar.utils.calcWorkShift
import cyzen.shiftcalendar.utils.getBaseTimeAndNamePair
import cyzen.shiftcalendar.utils.nameType
import cyzen.shiftcalendar.utils.nightMethod
import cyzen.shiftcalendar.utils.shiftType
import cyzen.shiftcalendar.utils.sortMethod
import cyzen.utils.getMyColor
import cyzen.utils.startAct
import cyzen.utils.toast

class MainAct : AppCompatActivity() {

    private val tvTitle: TextView by lazy { findViewById(R.id.tv_title) }
    private val ivInfo: ImageView by lazy { findViewById(R.id.iv_info) }
    private val ivMore: ImageView by lazy { findViewById(R.id.iv_more) }

    private val calendarView: CalendarView by lazy { findViewById(R.id.calendarView) }

    private val infoDialog by lazy { InfoDialog(this, calendarView.curYear, calendarView.curMonth) }

    private var selectedYear = 0
    private var selectedMonth = 0

    private val colorArr by lazy { //每组的颜色
        arrayOf(
            getMyColor(R.color.group_a),
            getMyColor(R.color.group_b),
            getMyColor(R.color.group_c),
            getMyColor(R.color.group_d)
        )
    }

    //存储已计算过的月份
    private val loadedMonthSet = mutableSetOf<Pair<Int, Int>>()

    //存储所有已计算过的日程
    private val loadedSchemeMap = HashMap<String, Calendar>(16)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.act_main)

        tvTitle.text = "${calendarView.curYear}年${calendarView.curMonth}月"
        tvTitle.setOnClickListener {
            if (calendarView.isYearSelectLayoutVisible) { //年视图
                calendarView.scrollToYear(calendarView.curYear, true) //返回今年
            } else { //月视图
                if (calendarView.curYear != selectedYear || calendarView.curMonth != selectedMonth) {
                    calendarView.scrollToCurrent(true) //返回今天
                } else calendarView.showYearSelectLayout(calendarView.curYear)
            }
        }

        ivInfo.setOnClickListener {
            if (timeAndNamePairs.isEmpty()) toast(R.string.loading) //不可能发生，但以防万一
            else infoDialog.show()
        }
        ivMore.setOnClickListener {
            startAct<SettingsAct>()
        }

        calendarView.apply {
            selectedYear = curYear
            selectedMonth = curMonth

            setOnCalendarLongClickListener(object : CalendarView.OnCalendarLongClickListener {
                override fun onCalendarLongClickOutOfRange(calendar: Calendar) {}
                override fun onCalendarLongClick(calendar: Calendar) {}
            })

            setOnYearChangeListener { year ->
                selectedYear = year
                infoDialog.targetYear = year
                if (calendarView.isYearSelectLayoutVisible)
                    tvTitle.text = "${year}年" //仅在年视图下才设置，否则从不同年的月视图切换到今天也会执行
            }
            setOnYearViewChangeListener { isClose ->
                if (isClose) //修复不更改月情况下的显示
                    tvTitle.text = "${selectedYear}年${selectedMonth}月"
                else {
                    infoDialog.targetYear = selectedYear
                    infoDialog.targetMonth = 0 //年视图下显示年统计信息
                    tvTitle.text = "${selectedYear}年"
                }
            }

            setOnMonthChangeListener { year, month ->
                selectedYear = year
                selectedMonth = month
                infoDialog.targetYear = year
                infoDialog.targetMonth = month
                tvTitle.text = "${year}年${month}月"
                loadThreeMonthSchemes(year, month)
            }
        }

        refreshScheme()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (calendarView.isYearSelectLayoutVisible)
                    calendarView.closeYearSelectLayout()
                else finish()
            }
        })

    }

    private fun loadThreeMonthSchemes(year: Int, month: Int) {
        var needsUpdate = false
        val calendar = java.util.Calendar.getInstance()
        calendar.set(year, month - 1, 1, 0, 0, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        calendar.add(java.util.Calendar.MONTH, -1)

        //循环处理3个月
        var i = 0
        while (i++ < 3) {
            val y = calendar.get(java.util.Calendar.YEAR)
            val m = calendar.get(java.util.Calendar.MONTH)
            val pair = y to m

            if (!loadedMonthSet.contains(pair)) { //如果该月没加载过，才计算
                val monthData = getSingleMonthSchemeMap(y, m)
                loadedSchemeMap.putAll(monthData)
                loadedMonthSet.add(pair)
                needsUpdate = true
            }
            calendar.add(java.util.Calendar.MONTH, 1)
        }

        //仅需要时更新
        if (needsUpdate) calendarView.setSchemeDate(loadedSchemeMap)
    }

    private fun getSingleMonthSchemeMap(year: Int, month: Int): Map<String, Calendar> {
        val schemeMap = HashMap<String, Calendar>(32)
        val calendar = java.util.Calendar.getInstance()
        calendar.set(year, month, 1, 0, 0, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)

        val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

        for (i in 1..daysInMonth) {
            val currentTime = calendar.timeInMillis
            val scheme = getSchemeCalendar(year, month, i, currentTime)
            schemeMap[scheme.toString()] = scheme
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        return schemeMap
    }

    private fun refreshScheme() {
        shiftType = Prefs.shiftType
        nameType = Prefs.nameType
        sortMethod = Prefs.sortMethod
        nightMethod = Prefs.nightMethod
        showOffDuty = Prefs.showOffDuty
        timeAndNamePairs = arrayOf(getBaseTimeAndNamePair(1), getBaseTimeAndNamePair(2), getBaseTimeAndNamePair(3), getBaseTimeAndNamePair(4))

        loadThreeMonthSchemes(selectedYear, selectedMonth)
    }

    private fun getSchemeCalendar(year: Int, month: Int, day: Int, timeInMillis: Long): Calendar =
        Calendar().apply {
            this.year = year
            this.month = month + 1 //calendarview的month是从1开始的
            this.day = day
            schemes = arrayListOf<Calendar.Scheme>()

            val a = calcWorkShift(timeInMillis, timeAndNamePairs[0])
            val b = calcWorkShift(timeInMillis, timeAndNamePairs[1])
            val c = calcWorkShift(timeInMillis, timeAndNamePairs[2])
            val d = calcWorkShift(timeInMillis, timeAndNamePairs[3])

            if (sortMethod == 1) { //按上班时间排序
                val list = listOf(a to 0, b to 1, c to 2, d to 3)
                list.sortedBy { it.first.second }.forEach {
                    if (showOffDuty || it.first.second != 4)
                        schemes.add(Calendar.Scheme(colorArr[it.second], it.first.first))
                }
            } else { //按名称排序
                if (showOffDuty || a.second != 4) schemes.add(Calendar.Scheme(colorArr[0], a.first))
                if (showOffDuty || b.second != 4) schemes.add(Calendar.Scheme(colorArr[1], b.first))
                if (showOffDuty || c.second != 4) schemes.add(Calendar.Scheme(colorArr[2], c.first))
                if (showOffDuty || d.second != 4) schemes.add(Calendar.Scheme(colorArr[3], d.first))
            }
        }

    private var showOffDuty = false

    /**
     * 检测是否需要根据新设置刷新日历
     */
    private fun refreshCalendar() {
        if (shiftType != Prefs.shiftType ||
            nameType != Prefs.nameType ||
            sortMethod != Prefs.sortMethod ||
            nightMethod != Prefs.nightMethod ||
            showOffDuty != Prefs.showOffDuty
        ) {
            //更改设置后清空缓存重新计算
            loadedMonthSet.clear()
            loadedSchemeMap.clear()
            refreshScheme()
            return
        }
    }

    override fun onResume() {
        super.onResume()
        //刷新日历
        refreshCalendar()
    }

    companion object {
        var timeAndNamePairs: Array<Pair<Long, String>> = arrayOf()
    }

}