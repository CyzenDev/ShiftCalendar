package cyzen.shiftcalendar.calendar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.TextUtils
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.MonthView
import cyzen.shiftcalendar.Prefs
import cyzen.shiftcalendar.R
import cyzen.shiftcalendar.utils.getStatutoryHolidayDays
import cyzen.utils.dp2px
import cyzen.utils.getMyColor
import cyzen.utils.sp2px
import kotlin.math.min

class CustomMonthView(context: Context) : MonthView(context) {

    /**
     * 日程文本画笔
     */
    private val mSchemeTextPaint = Paint()

    /**
     * 周末文本画笔
     */
    private val mWeekendTextPaint = Paint()

    /**
     * 节假日文本画笔
     */
    private val mHolidayTextPaint = Paint()

    /**
     * 非选择状态下今天的边框
     */
    private val mCurrentDayBorderPaint = Paint()

    /**
     * 上下边距
     */
    private val mPaddingTop: Int by lazy { context.dp2px(5f) }

    /**
     * 左右边距
     */
    private val mPaddingLeft: Int by lazy { context.dp2px(1.5f) }

    /**
     * 边缘圆角半径
     */
    private var mCornerRadius: Float = 0f


    private val space: Float by lazy { context.dp2px(2f).toFloat() }
    private val heightText: Float by lazy { context.sp2px(11f).toFloat() }
    private val textSize10: Float by lazy { context.sp2px(10f).toFloat() }
    private val textSize11: Float by lazy { context.sp2px(11f).toFloat() }

    private var showSchemeBg = false

    init {
        mSchemeTextPaint.textSize = context.sp2px(10f).toFloat()
        mSchemeTextPaint.setColor(Color.WHITE)
        mSchemeTextPaint.isAntiAlias = true
        mSchemeTextPaint.isFakeBoldText = true
        mSchemeTextPaint.textAlign = Paint.Align.CENTER

        mWeekendTextPaint.setColor(context.getMyColor(R.color.current_month_weekend_text_color))
        mWeekendTextPaint.isAntiAlias = true
        mWeekendTextPaint.isFakeBoldText = true
        mWeekendTextPaint.textAlign = Paint.Align.CENTER

        mHolidayTextPaint.setColor(context.getMyColor(R.color.pink_500))
        mHolidayTextPaint.isAntiAlias = true
        mHolidayTextPaint.isFakeBoldText = true
        mHolidayTextPaint.textAlign = Paint.Align.CENTER

        mCurrentDayBorderPaint.setColor(context.getMyColor(R.color.blue_accent))
        mCurrentDayBorderPaint.isAntiAlias = true
        mCurrentDayBorderPaint.style = Paint.Style.STROKE
        mCurrentDayBorderPaint.strokeWidth = context.dp2px(1.5f).toFloat()
    }

    override fun onPreviewHook() {
        mWeekendTextPaint.textSize = mCurDayTextPaint.textSize
        mHolidayTextPaint.textSize = mCurMonthLunarTextPaint.textSize

        mCornerRadius = min(mItemWidth, mItemHeight) / 5f

        showSchemeBg = Prefs.showSchemeBg
        if (showSchemeBg) {
            mSchemeTextPaint.textSize = textSize10
            mSchemeTextPaint.setColor(Color.WHITE)
        } else {
            mSchemeTextPaint.textSize = textSize11
        }
    }

    override fun onDrawSelected(canvas: Canvas, calendar: Calendar, x: Int, y: Int, hasScheme: Boolean): Boolean {
        val left: Float = x.toFloat() + mPaddingLeft
        val right: Float = left + mItemWidth.toFloat() - mPaddingLeft * 2
        val top: Float = y.toFloat() + mPaddingTop
        val bottom: Float = top + mItemHeight.toFloat() - mPaddingTop * 2
        if (isTouchDown && mCurrentItem == mItems.indexOf(getIndex())) {
            //点击当前选中的item, 显示缩放效果
            canvas.drawRoundRect(left + mPaddingLeft, top + mPaddingTop, right - mPaddingLeft, bottom - mPaddingTop, mCornerRadius, mCornerRadius, mSelectedPaint)
        } else {
            canvas.drawRoundRect(left, top, right, bottom, mCornerRadius, mCornerRadius, mSelectedPaint)
        }
        return true
    }

    override fun onDrawScheme(canvas: Canvas, calendar: Calendar, x: Int, y: Int) {}

    /**
     * 用于存放法定节假日剩余天数
     */
    private var holidaysLeft = 0

    override fun onDrawText(canvas: Canvas, calendar: Calendar, x: Int, y: Int, hasScheme: Boolean, isSelected: Boolean) {
        //绘制分割线
        canvas.drawLine(x.toFloat(), y.toFloat(), x.toFloat() + mItemWidth, y.toFloat(), mSelectedPaint)

        //背景区域坐标
        val left: Float = x.toFloat() + mPaddingLeft
        val right: Float = left + mItemWidth.toFloat() - mPaddingLeft * 2
        val top: Float = y.toFloat() + mPaddingTop
        val bottom: Float = top + mItemHeight.toFloat() - mPaddingTop * 2

        val xText: Float = x + mItemWidth / 2f
        val yText: Float = y + mItemHeight / 4.4f
        val yLunarText: Float = yText + mSelectTextPaint.textSize * 0.8f

        if (calendar.isCurrentDay && !isSelected) {//非选择状态下的当前日期背景框
            canvas.drawRoundRect(left, top, right, bottom, mCornerRadius, mCornerRadius, mCurrentDayBorderPaint)
        }

        //法定节假日
        var isHoliday = holidaysLeft > 0
        if (!isHoliday) {
            holidaysLeft = getStatutoryHolidayDays(calendar.traditionFestival, calendar.gregorianFestival)
            isHoliday = holidaysLeft > 0;
        }
        holidaysLeft--

        if (isSelected) { //当前选中的日期
            canvas.drawText(calendar.day.toString(), xText, yText, if (calendar.isCurrentDay) mCurDayTextPaint else mSelectTextPaint)
            canvas.drawText(
                calendar.lunar,
                xText,
                yLunarText,
                if (isHoliday) mHolidayTextPaint
                else if (calendar.isCurrentDay) mCurDayLunarTextPaint else mSelectedLunarTextPaint
            )
        } else {
            canvas.drawText(
                calendar.day.toString(), xText, yText,
                if (calendar.isCurrentDay)
                    mCurDayTextPaint
                else if (calendar.isCurrentMonth)
                    if (calendar.isWeekend) mWeekendTextPaint else mCurMonthTextPaint
                else mOtherMonthTextPaint
            )

            //当前月份的农历
            canvas.drawText(
                calendar.lunar, xText, yLunarText,
                if (calendar.isCurrentMonth) {
                    if (isHoliday) mHolidayTextPaint
                    else if (calendar.isCurrentDay) mCurDayLunarTextPaint
                    else if (!TextUtils.isEmpty(calendar.solarTerm) || !TextUtils.isEmpty(calendar.gregorianFestival) || !TextUtils.isEmpty(calendar.traditionFestival)) mSelectedLunarTextPaint
                    else mCurMonthLunarTextPaint
                } else mOtherMonthLunarTextPaint
            )

            //其他月份的农历
//            canvas.drawText(
//                calendar.lunar, xText, yLunarText,
//                if (calendar.isCurrentDay)
//                    mCurDayLunarTextPaint
//                else if (calendar.isCurrentMonth) {
//                    if (!TextUtils.isEmpty(calendar.solarTerm) || !TextUtils.isEmpty(calendar.gregorianFestival) || !TextUtils.isEmpty(calendar.traditionFestival)) mSelectedLunarTextPaint
//                    else mCurMonthLunarTextPaint
//                } else mOtherMonthLunarTextPaint
//            )
        }


        //日程
        val schemes = calendar.schemes
        if (schemes == null || schemes.isEmpty()) return

        val heightBg = heightText + space

        var leftBg: Float = x + mPaddingLeft + space
        var rightBg: Float = left + mItemWidth - mPaddingLeft * 2 - space
        var topBg: Float = yLunarText + mPaddingTop
        var bottomBg: Float = topBg + heightBg

        val xSchemeText: Float = leftBg + (rightBg - leftBg) / 2 //居中x
        var ySchemeText: Float = bottomBg - space
        for (scheme in schemes) {
            if (showSchemeBg) {
                mSchemePaint.setColor(scheme.shcemeColor)
                canvas.drawRoundRect(leftBg, topBg, rightBg, bottomBg, space, space, mSchemePaint)
            } else mSchemeTextPaint.setColor(scheme.shcemeColor)
            canvas.drawText(scheme.scheme, xSchemeText, ySchemeText, mSchemeTextPaint)

            topBg = bottomBg + space
            bottomBg = topBg + heightBg
            ySchemeText = bottomBg - space
        }
    }

}