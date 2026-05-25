package cyzen.shiftcalendar.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ListView
import androidx.core.net.toUri
import cyzen.shiftcalendar.R
import cyzen.shiftcalendar.adapter.MyLvAdapter
import cyzen.shiftcalendar.bean.ListBean
import cyzen.utils.tryCatch

class LicenseAct : Activity() {

    private val mList: MutableList<ListBean> = arrayListOf()

    private val listView: ListView by lazy { findViewById(R.id.listView) }

    private val githubUrl = "https://github.com/"
    private val licenseApache = "Apache License 2.0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.act_license)
        actionBar?.setDisplayHomeAsUpEnabled(true)

        mList.add(ListBean("Android Jetpack", licenseApache))
        mList.add(ListBean("CalendarView", licenseApache))
        mList.add(ListBean("Material Design icons", licenseApache))
        mList.add(ListBean("Pictogrammers", licenseApache))

        listView.adapter = MyLvAdapter(mList)
        listView.setOnItemClickListener { _: AdapterView<*>?, _: View, pos: Int, _: Long ->
            val url = when (pos) {
                0 -> "androidx/androidx"
                1 -> "huanghaibin-dev/CalendarView"
                3 -> "google/material-design-icons"
                4 -> "https://pictogrammers.com"
                else -> ""
            }
            openUrl(url)
        }

    }

    private fun openUrl(url: String) {
        tryCatch {
            if (url.isNotEmpty()) {
                val url = if (url.startsWith("http")) url else "$githubUrl$url"
                startActivity(Intent(Intent.ACTION_VIEW).setData(url.toUri()))
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}