package com.example.dictionaryapp.extensions

import android.view.View
import android.widget.TextView

fun TextView.setTextOrHide(titleView: TextView, text: String?) {
    if (text.isNullOrBlank() || text == "—") {
        this.visibility = View.GONE
        titleView.visibility = View.GONE
    } else {
        this.visibility = View.VISIBLE
        titleView.visibility = View.VISIBLE
        this.text = text
    }
}
