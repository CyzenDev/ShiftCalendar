package cyzen.shiftcalendar.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.LunarCalendar
import cyzen.shiftcalendar.R
import cyzen.shiftcalendar.ui.MainAct
import cyzen.shiftcalendar.utils.calcWorkShiftType
import cyzen.shiftcalendar.utils.dayInMillis
import cyzen.shiftcalendar.utils.getBaseTime
import cyzen.shiftcalendar.utils.getStatutoryHolidayDays
import cyzen.shiftcalendar.utils.shiftType

class InfoDialog(val context: Context, var targetYear: Int, var targetMonth: Int) : BottomSheetDialog(context, R.layout.dialog_info) {

    private lateinit var tvValue: TextView

    private val classNames = Array(MainAct.timeAndNamePairs.size) { "" }

    fun getYearInfo(): String {
        val shiftsList = MutableList(4) { IntArray(4) } //倒班个数列表
        val holidayArray = IntArray(4) //节假日倒班个数列表

        val calendar = java.util.Calendar.getInstance()
        calendar.set(targetYear, java.util.Calendar.JANUARY, 1, 0, 0, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)

        val timeInMillisEnd = java.util.Calendar.getInstance().run {
            set(targetYear, java.util.Calendar.DECEMBER, 31, 0, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            timeInMillis
        }

        //用于存放法定节假日剩余天数
        var holidaysLeft = 0

        var timeInMillis = calendar.timeInMillis
        while (timeInMillis <= timeInMillisEnd) {
            val schemeADay = getSchemeCalendar(
                targetYear,
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH),
                timeInMillis
            )

            val cal = schemeADay.first
            LunarCalendar.setupLunarCalendar(cal)

            //法定节假日
            var isHoliday = holidaysLeft > 0
            if (!isHoliday) {
                holidaysLeft = getStatutoryHolidayDays(cal.traditionFestival, cal.gregorianFestival)
                isHoliday = holidaysLeft > 0;
            }
            holidaysLeft--

            //计算每个班组上班数量
            for (i in 0..3) {
                val pos = schemeADay.second[i]
                shiftsList[i][pos - 1]++
                if (isHoliday && pos != 4) holidayArray[i]++
            }

            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)//增加一天
            timeInMillis += dayInMillis
        }

        val aInfo = getShiftInfo(shiftsList[0])
        val bInfo = getShiftInfo(shiftsList[1])
        val cInfo = getShiftInfo(shiftsList[2])
        val dInfo = getShiftInfo(shiftsList[3])

        val aStr = "${MainAct.timeAndNamePairs[0].second} ${aInfo.first}个班  ${aInfo.second}"
        val bStr = "${MainAct.timeAndNamePairs[1].second} ${bInfo.first}个班  ${bInfo.second}"
        val cStr = "${MainAct.timeAndNamePairs[2].second} ${cInfo.first}个班  ${cInfo.second}"
        val dStr = "${MainAct.timeAndNamePairs[3].second} ${dInfo.first}个班  ${dInfo.second}"

        return "${targetYear}年\n$aStr\n$bStr\n$cStr\n$dStr${getHolidayInfo(holidayArray)}"
    }

    fun getMonthInfo(): String {
        val shiftsList = MutableList(4) { IntArray(4) } //倒班个数列表
        val holidayArray = IntArray(4) //节假日倒班个数列表

        val month = targetMonth - 1 //由于传入的是calendarview里的month，所以减1
        val calendar = java.util.Calendar.getInstance()
        calendar.set(targetYear, month, 1, 0, 0, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

        //用于存放法定节假日剩余天数
        var holidaysLeft = 0

        for (day in 1..daysInMonth) {
            val schemeADay = getSchemeCalendar(targetYear, month, day, calendar.timeInMillis)

            val cal = schemeADay.first
            LunarCalendar.setupLunarCalendar(cal)

            //法定节假日
            var isHoliday = holidaysLeft > 0
            if (!isHoliday) {
                holidaysLeft = getStatutoryHolidayDays(cal.traditionFestival, cal.gregorianFestival)
                isHoliday = holidaysLeft > 0;
            }
            holidaysLeft--

            //计算每个班组上班数量
            for (i in 0..3) {
                val pos = schemeADay.second[i]
                shiftsList[i][pos - 1]++
                if (isHoliday && pos != 4) holidayArray[i]++
            }

            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }

        val aInfo = getShiftInfo(shiftsList[0])
        val bInfo = getShiftInfo(shiftsList[1])
        val cInfo = getShiftInfo(shiftsList[2])
        val dInfo = getShiftInfo(shiftsList[3])

        val aStr = "${MainAct.timeAndNamePairs[0].second} ${aInfo.first}个班  ${aInfo.second}"
        val bStr = "${MainAct.timeAndNamePairs[1].second} ${bInfo.first}个班  ${bInfo.second}"
        val cStr = "${MainAct.timeAndNamePairs[2].second} ${cInfo.first}个班  ${cInfo.second}"
        val dStr = "${MainAct.timeAndNamePairs[3].second} ${dInfo.first}个班  ${dInfo.second}"

        return "${targetYear}年${targetMonth}月\n$aStr\n$bStr\n$cStr\n$dStr${getHolidayInfo(holidayArray)}"
    }

    private fun getSchemeCalendar(year: Int, month: Int, day: Int, timeInMillis: Long): Pair<Calendar, IntArray> =
        Calendar().run {
            this.year = year
            this.month = month + 1
            this.day = day

            val a = calcWorkShiftType(timeInMillis, getBaseTime(1))
            val b = calcWorkShiftType(timeInMillis, getBaseTime(2))
            val c = calcWorkShiftType(timeInMillis, getBaseTime(3))
            val d = calcWorkShiftType(timeInMillis, getBaseTime(4))
            this to intArrayOf(a, b, c, d)
        }

    private fun getHolidayInfo(holidayList: IntArray): String {
        val aHoliday = holidayList[0]
        val bHoliday = holidayList[1]
        val cHoliday = holidayList[2]
        val dHoliday = holidayList[3]

        //都为0天时不显示
        if (aHoliday == 0 && bHoliday == 0 && cHoliday == 0 && dHoliday == 0) return ""
        return "\n法定节假日 ${classNames[0]}: $aHoliday  ${classNames[1]}: $bHoliday  ${classNames[2]}: $cHoliday  ${classNames[3]}: $dHoliday"
    }

    private fun getShiftInfo(intArray: IntArray): Pair<Int, String> {
        val a = intArray[0] //早班
        val b = intArray[1] //中班
        val c = intArray[2] //晚班
        val d = intArray[3] //休息
        return (a + b + c) to if (shiftType == 1) "早: $a  中: $b  晚: $c  休: $d" else "早: $a  晚: $c  休: $d"
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun initView() {
        dialog.apply {
            val ivSlider = findViewById<ImageView>(R.id.iv_slider)
            ivSlider.setOnTouchListener(object : View.OnTouchListener {
                var downY: Float = 0f
                var movedY: Float = 0f

                override fun onTouch(v: View, event: MotionEvent): Boolean {
                    if (!dialog.isShowing || window == null) return false
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            downY = event.rawY
                        }

                        MotionEvent.ACTION_MOVE -> {
                            movedY = event.rawY - downY

                            if (movedY < 0) movedY = 0f
                            else window!!.decorView.translationY = movedY
                        }

                        MotionEvent.ACTION_UP -> {
                            if (movedY <= window!!.decorView.height * 0.3f)  //滑动小于30%不隐藏
                                openDialog()
                            else closeDialog()
                        }
                    }
                    return false
                }
            })

            tvValue = findViewById(R.id.tv_value)
        }
    }

    override fun initData() {
        tvValue.setText(R.string.loading) //每次显示都把文字设置成加载中，防止view长度变短导致动画无法正常显示
        tvValue.post {
            for (i in MainAct.timeAndNamePairs.indices) {
                classNames[i] = MainAct.timeAndNamePairs[i].second
            }

            var text = getYearInfo()
            if (targetMonth != 0) { //年视图不显示月统计
                text += "\n\n${getMonthInfo()}"
            }
            tvValue.text = text
        }
    }

}