package cyzen.shiftcalendar.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.core.net.toUri
import cyzen.shiftcalendar.R
import cyzen.shiftcalendar.adapter.CardLvAdapter
import cyzen.shiftcalendar.bean.ListBean
import cyzen.utils.getPackageInfo
import cyzen.utils.startAct
import cyzen.utils.toast
import cyzen.utils.tryCatch
import java.util.Calendar

class AboutAct : Activity() {

    private val llApp: LinearLayout by lazy { findViewById(R.id.ll_app) }
    private val tvVersion: TextView by lazy { findViewById(R.id.tv_version) }
    private val listView: ListView by lazy { findViewById(R.id.listView) }

    private val llApp1: LinearLayout by lazy { findViewById(R.id.ll_app_1) }
    private val llApp2: LinearLayout by lazy { findViewById(R.id.ll_app_2) }
    private val llApp3: LinearLayout by lazy { findViewById(R.id.ll_app_3) }
    private val llApp4: LinearLayout by lazy { findViewById(R.id.ll_app_4) }

    private val tvCopyright: TextView by lazy { findViewById(R.id.tv_copyright) }

    private val mList: MutableList<ListBean> = arrayListOf()

    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.act_about)
        actionBar?.setDisplayHomeAsUpEnabled(true)
        actionBar?.elevation = 0f

        llApp.setOnClickListener {
            if (dialog != null && dialog!!.isShowing) dialog!!.dismiss()
            dialog = AlertDialog.Builder(this)
                .setTitle(R.string.about)
                .setMessage(R.string.about_app)
                .setPositiveButton(R.string.ok, null)
                .show()
        }

        tvVersion.text = packageManager.getPackageInfo(packageName).versionName

        mList.add(ListBean(R.drawable.ic_assignment, R.string.changelog, null, null, 0, null))
        mList.add(ListBean(R.drawable.ic_share, R.string.share, R.string.share_tips, null, 0, null))
        mList.add(ListBean(R.drawable.ic_feedback, R.string.feedback, R.string.feedback_tips, null, 0, null))
        mList.add(ListBean(R.drawable.ic_money, R.string.donate, R.string.donate_tips, null, 0, null))
        mList.add(ListBean(R.drawable.ic_github, R.string.open_source_license, null, null, 0, null))

        listView.adapter = CardLvAdapter(mList)
        listView.setOnItemClickListener { _: AdapterView<*>?, view: View, pos: Int, _: Long ->
            when (pos) {
                0 -> {
                    if (dialog != null && dialog!!.isShowing) dialog!!.dismiss()
                    dialog = AlertDialog.Builder(this)
                        .setTitle(R.string.changelog)
                        .setMessage(getChangeLog())
                        .setPositiveButton(R.string.ok, null)
                        .show()
                }

                1 -> tryCatch({
                    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("application/vnd.android.package-archive").apply {
                        putExtra(Intent.EXTRA_STREAM, packageCodePath.toUri())
                    }, getString(R.string.share_app)))
                }, {
                    printStackTrace()
                    toast(R.string.failed)
                })

                2 -> {

                }

                3 -> {
                    tryCatch({
                        startActivity(
                            Intent(Intent.ACTION_VIEW).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                .setData(("alipayqr://platformapi/startapp?saId=10000007&clientVersion=3.7.0.0718&qrcode=" + "https://qr.alipay.com/FKX02683O8FLX0BMQCLJC4").toUri())
                        )
                    }, {
                        printStackTrace()
                        toast(R.string.alipay_open_failed, true)
                    })
                }

                4 -> startAct<LicenseAct>()
            }
        }

        llApp1.setOnClickListener { openApp("cyzen.jigsaw", "ui.MainAct") }
        llApp2.setOnClickListener { openApp("cyzen.weather", "ui.WeatherAct") }
        llApp3.setOnClickListener { openApp("com.cyzen.toolbox", "ui.activities.MainActivity") }
        llApp4.setOnClickListener { openApp("com.cyzen.flashlight", "ui.Main") }

        tvCopyright.text = getString(R.string.copyright_text, Calendar.getInstance().get(Calendar.YEAR))

    }

    private fun getChangeLog(): SpannableStringBuilder {
        val nl2 = "\n\n"
        val changeLog = arrayOf(
            "1.6" to R.string.changelog_v1_6,
            "1.5" to R.string.changelog_v1_5,
            "1.4" to R.string.changelog_v1_4,
            "1.3" to R.string.changelog_v1_3,
            "1.2" to R.string.changelog_v1_2,
            "1.1" to R.string.changelog_v1_1
        )

        val spannableStringBuilder = SpannableStringBuilder()
        tryCatch {
            for (i in changeLog.indices) {
                val spannableString = SpannableString(changeLog[i].first)
                spannableString.setSpan(StyleSpan(Typeface.BOLD_ITALIC), 0, spannableString.length, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannableStringBuilder.append(spannableString).append("\n").append("- ")
                    .append(getString(changeLog[i].second).replace("|", "\n- "))
                    .append(if (i == changeLog.size - 1) "" else nl2)
            }
        }
        return spannableStringBuilder
    }

    private fun openApp(pkgName: String, clsName: String) {
        startAct(Intent(Intent.ACTION_MAIN).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK).setClassName(pkgName, "$pkgName.$clsName"))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) finish()
        return true
    }
}