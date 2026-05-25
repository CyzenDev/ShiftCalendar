package cyzen.shiftcalendar.calendar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.YearView
import cyzen.shiftcalendar.R
import cyzen.utils.dp2px
import cyzen.utils.getMyColor
import cyzen.utils.sp2px
import kotlin.math.min

class CustomYearView(context: Context) : YearView(context) {

    private var weekStrArr: Array<String>? = null
    private var monthStrArr: Array<String>? = null

    /**
     * 周末文本画笔
     */
    private val mWeekendTextPaint = Paint()

    /**
     * 闰年文本画笔
     */
    private val mLeapYearTextPaint = Paint()

    private val mTextPadding: Int by lazy { context.dp2px(3f) }
    private val mLeapPadding: Int by lazy { context.dp2px(6f) }

    init {
        mLeapYearTextPaint.textSize = context.sp2px(15f).toFloat()
        mLeapYearTextPaint.setColor(context.getMyColor(R.color.current_month_lunar_text_color))
        mLeapYearTextPaint.isAntiAlias = true
        mLeapYearTextPaint.isFakeBoldText = true

        mWeekendTextPaint.setColor(context.getMyColor(R.color.current_month_weekend_text_color))
        mWeekendTextPaint.isAntiAlias = true
        mWeekendTextPaint.isFakeBoldText = true
        mWeekendTextPaint.textAlign = Paint.Align.CENTER

        mSelectedPaint.color = context.getMyColor(R.color.selected_theme_color)
    }

    override fun onPreviewHook() {
        weekStrArr = context.resources.getStringArray(mDelegate.weekStringResId)
        monthStrArr = context.resources.getStringArray(mDelegate.monthStringResId)

        mWeekendTextPaint.textSize = mWeekTextPaint.textSize
    }

    override fun onDrawMonth(canvas: Canvas, year: Int, month: Int, x: Int, y: Int, width: Int, height: Int) {
        val text = monthStrArr!![month - 1]

        //当前月为强调色
        if (mDelegate.currentDay.year == year && mDelegate.currentDay.month == month)
            mMonthTextPaint.setColor(mCurDayTextPaint.color)

        canvas.drawText(text, x + mItemWidth / 2f - mTextPadding, y + mMonthTextBaseLine, mMonthTextPaint)
        if (month == 2 && isLeapYear(year)) {
            val textWidth = getTextWidth(mMonthTextPaint, text)

            canvas.drawText("闰年", x + mItemWidth / 2f - mTextPadding + textWidth + mLeapPadding, y + mMonthTextBaseLine, mLeapYearTextPaint)
        }
    }

    private fun getTextWidth(paint: Paint, text: String): Float {
        return paint.measureText(text)
    }

    override fun onDrawWeek(canvas: Canvas, week: Int, x: Int, y: Int, width: Int, height: Int) {
        canvas.drawText(weekStrArr!![week], x + width / 2f, y + mWeekTextBaseLine, mCurMonthTextPaint)
    }

    override fun onDrawSelected(canvas: Canvas, calendar: Calendar, x: Int, y: Int, hasScheme: Boolean): Boolean {
        val cx = x + mItemWidth / 2f
        val cy = y + mItemHeight / 2f
        val radius = min(mItemWidth, mItemHeight) / 8f * 5
        canvas.drawCircle(cx, cy, radius, mSelectedPaint)
        return true
    }

    override fun onDrawScheme(canvas: Canvas, calendar: Calendar, x: Int, y: Int) {
    }

    override fun onDrawText(canvas: Canvas, calendar: Calendar, x: Int, y: Int, hasScheme: Boolean, isSelected: Boolean) {
        val cx = x + mItemWidth / 2f
        val baselineY = mTextBaseLine + y

        canvas.drawText(
            calendar.day.toString(),
            cx,
            baselineY,
            if (calendar.isCurrentDay) mCurDayTextPaint
            else if (calendar.isWeekend) mWeekendTextPaint
            else mCurMonthTextPaint
        )
    }

    /**
     * 是否是闰年
     */
    private fun isLeapYear(year: Int): Boolean {
        return ((year % 4 == 0) && (year % 100 != 0)) || (year % 400 == 0)
    }

}