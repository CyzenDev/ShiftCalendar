package cyzen.shiftcalendar.ui

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.PopupMenu.OnMenuItemClickListener
import android.widget.TextView
import cyzen.shiftcalendar.Prefs
import cyzen.shiftcalendar.R
import cyzen.shiftcalendar.adapter.CardLvAdapter
import cyzen.shiftcalendar.bean.ListBean
import cyzen.utils.startAct
import java.util.Calendar


class SettingsAct : Activity() {

    private val lvSettings: ListView by lazy { findViewById(R.id.lv_settings) }
    private val lvOther: ListView by lazy { findViewById(R.id.lv_other) }
    private val tvCopyright: TextView by lazy { findViewById(R.id.tv_copyright) }

    private val mListSettings = arrayListOf<ListBean>()
    private val mListOther = arrayListOf<ListBean>()

    private var adapterSettings: CardLvAdapter? = null

    private val shiftTypeArr by lazy { arrayOf(getString(R.string.shift_type_three), getString(R.string.shift_type_two)) }
    private val nameTypeArr by lazy { arrayOf(getString(R.string.name_type_abcd), getString(R.string.name_type_number)) }
    private val sortMethodArr by lazy { arrayOf(getString(R.string.sort_method_time), getString(R.string.sort_method_name)) }
    private val nightMethodArr by lazy { arrayOf(getString(R.string.night_method_tomorrow), getString(R.string.night_method_today)) }

    private var popupMenu: PopupMenu? = null

    private fun showPopupMenu(itemView: View, menuArr: Array<String>, checkedPos: Int, listener: OnMenuItemClickListener) {
        val contentEnd = itemView.findViewById<TextView>(R.id.value_end) ?: return
        popupMenu?.dismiss()
        popupMenu = PopupMenu(itemView.context, contentEnd).apply {
            for (i in menuArr.indices) {
                if (checkedPos == i) menu.add(0, i + 1, 0, menuArr[i]).setCheckable(true).isChecked = true
                else menu.add(0, i + 1, 0, menuArr[i])
            }
            setOnMenuItemClickListener(listener)
            show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.act_settings)
        actionBar?.setDisplayHomeAsUpEnabled(true)

        refreshListSettings()

        lvSettings.adapter = adapterSettings
        lvSettings.setOnItemClickListener { parent, view, position, id ->
            when (position) {
                0 -> showPopupMenu(view, shiftTypeArr, Prefs.shiftType - 1) { item ->
                    Prefs.shiftType = item.itemId
                    refreshListSettings()
                    true
                }

                1 -> showPopupMenu(view, nameTypeArr, Prefs.nameType - 1) { item ->
                    Prefs.nameType = item.itemId
                    refreshListSettings()
                    true
                }

                2 -> showPopupMenu(view, sortMethodArr, Prefs.sortMethod - 1) { item ->
                    Prefs.sortMethod = item.itemId
                    refreshListSettings()
                    true
                }

                3 -> showPopupMenu(view, nightMethodArr, Prefs.nightMethod - 1) { item ->
                    Prefs.nightMethod = item.itemId
                    refreshListSettings()
                    true
                }

                4 -> {
                    Prefs.showOffDuty = !Prefs.showOffDuty
                    refreshListSettings()
                }

                5 -> {
                    Prefs.showSchemeBg = !Prefs.showSchemeBg
                    refreshListSettings()
                }
            }
        }


        mListOther.add(ListBean(0, R.string.shift_time_chart, null, null, R.drawable.ic_chevron_right, null))
        mListOther.add(ListBean(0, R.string.about, null, null, R.drawable.ic_chevron_right, null))
        lvOther.adapter = CardLvAdapter(mListOther)
        lvOther.setOnItemClickListener { parent, view, position, id ->
            when (position) {
                0 -> startAct<ShiftTimeAct>()
                1 -> startAct<AboutAct>()
            }
        }

        tvCopyright.text = getString(R.string.copyright_text, Calendar.getInstance().get(Calendar.YEAR))
    }

    private fun refreshListSettings() {
        if (!mListSettings.isEmpty()) mListSettings.clear()

        mListSettings.add(ListBean(0, R.string.shift_type, R.string.shift_type_tips, shiftTypeArr[Prefs.shiftType - 1], 0, null))
        mListSettings.add(ListBean(0, R.string.name_type, R.string.name_type_tips, nameTypeArr[Prefs.nameType - 1], 0, null))
        mListSettings.add(ListBean(0, R.string.sort_method, R.string.sort_method_tips, sortMethodArr[Prefs.sortMethod - 1], 0, null))
        mListSettings.add(ListBean(0, R.string.night_method, R.string.night_method_tips, nightMethodArr[Prefs.nightMethod - 1], 0, null))

        mListSettings.add(ListBean(0, R.string.show_holiday, R.string.show_holiday_tips, null, 0, Prefs.showOffDuty))
        mListSettings.add(ListBean(0, R.string.show_scheme_bg, R.string.show_scheme_bg_tips, null, 0, Prefs.showSchemeBg))

        if (adapterSettings == null) {
            adapterSettings = CardLvAdapter(mListSettings)
        } else adapterSettings!!.notifyDataSetChanged()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}