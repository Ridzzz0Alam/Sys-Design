package com.sysdesign.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Opens [url] in the browser, or says so when nothing on the phone can. */
fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        Toast.makeText(context, "Could not open link in browser", Toast.LENGTH_SHORT).show()
    }
}
