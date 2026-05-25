package cyzen.shiftcalendar.dialog

import android.animation.Animator
import android.app.AlertDialog
import android.content.Context
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.view.animation.Interpolator
import cyzen.shiftcalendar.R

/**
 * 自定义的底部dialog
 */
abstract class BottomSheetDialog(context: Context, themeResId: Int) {

    private val interpolator: Interpolator by lazy { AnimationUtils.loadInterpolator(context, android.R.interpolator.accelerate_quad) }

    val dialog: AlertDialog by lazy {
        AlertDialog.Builder(context, R.style.AppTheme_AlertDialog_Bottom)
            .setView(themeResId)
            .create()
            .apply {
                window?.apply {
                    decorView.setPadding(0, 0, 0, 0)
                    setGravity(Gravity.BOTTOM)
                    setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
                }
            }
    }

    var viewInitialized = false

    /**
     * 第一次加载view进行`findViewById`之类的初始化，**只执行一次**
     */
    abstract fun initView()

    /**
     * 对数据进行处理渲染到view上
     */
    abstract fun initData()

    fun show() {
        if (!dialog.isShowing) dialog.show()

        if (!viewInitialized) {
            initView()
            initData()
            viewInitialized = true
        } else initData()
    }

    fun openDialog() {
        dialog.window?.apply {
            decorView.animate().translationY(0f).setDuration(300).setInterpolator(interpolator)
                .setListener(object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {
                    }

                    override fun onAnimationEnd(animation: Animator) {
                    }

                    override fun onAnimationCancel(animation: Animator) {
                    }

                    override fun onAnimationRepeat(animation: Animator) {
                    }
                }).start()
        }
    }

    fun closeDialog() {
        dialog.window?.apply {
            decorView.animate().translationY(decorView.height.toFloat()).setDuration(300).setInterpolator(interpolator)
                .setListener(object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {
                    }

                    override fun onAnimationEnd(animation: Animator) {
                        dialog.dismiss()
                        decorView.translationY = 0f
                    }

                    override fun onAnimationCancel(animation: Animator) {
                    }

                    override fun onAnimationRepeat(animation: Animator) {
                    }
                }).start()

        }
    }


}