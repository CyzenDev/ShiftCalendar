package cyzen.shiftcalendar

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val PREFS_NAME = "prefs"


    /**
     * # 倒班类型
     */
    var shiftType: Int
        get() = preferences.getInt(SHIFT_TYPE, 1)
        set(value) = edit.putInt(SHIFT_TYPE, value).apply()
    private const val SHIFT_TYPE = "shift_type"

    /**
     * # 班组名称类型
     */
    var nameType: Int
        get() = preferences.getInt(NAME_TYPE, 1)
        set(value) = edit.putInt(NAME_TYPE, value).apply()
    private const val NAME_TYPE = "name_type"

    /**
     * # 排序方式
     */
    var sortMethod: Int
        get() = preferences.getInt(SORT_METHOD, 1)
        set(value) = edit.putInt(SORT_METHOD, value).apply()
    private const val SORT_METHOD = "sort_method"

    /**
     * # 晚班计算方式
     */
    var nightMethod: Int
        get() = preferences.getInt(NIGHT_METHOD, 1)
        set(value) = edit.putInt(NIGHT_METHOD, value).apply()
    private const val NIGHT_METHOD = "night_method"

    /**
     * # 显示休息的班组
     */
    var showOffDuty: Boolean
        get() = preferences.getBoolean(SHOW_OFF_DUTY, false)
        set(value) = edit.putBoolean(SHOW_OFF_DUTY, value).apply()
    private const val SHOW_OFF_DUTY = "show_off_duty"

    /**
     * # 显示日程背景
     */
    var showSchemeBg: Boolean
        get() = preferences.getBoolean(SHOW_SCHEME_BG, false)
        set(value) = edit.putBoolean(SHOW_SCHEME_BG, value).apply()
    private const val SHOW_SCHEME_BG = "show_scheme_bg"


    val preferences: SharedPreferences by lazy {
        App.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val edit: SharedPreferences.Editor by lazy { preferences.edit() }
}