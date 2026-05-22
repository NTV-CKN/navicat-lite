package com.infix.navicatlite.utils

import android.view.View
import com.google.android.material.snackbar.Snackbar

object SnackbarUtils {
    fun showSnackbarBasic(view: View, txt: String, time: Int) {
        Snackbar.make(
            view,
            txt,
            time
        ).show()
    }

    fun showSnackbarConfirm(view: View, txt: String, onConfirmSnackbar: OnConfirmSnackbar) {
        Snackbar.make(
            view,
            txt,
            Snackbar.LENGTH_LONG
        )
            .setAction("Chấp nhận") {onConfirmSnackbar.onConfirm()}
            .show()
    }
}