package com.xcluice.blitz.engine

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Package name of WhatsApp, used for the direct WhatsApp share option. */
const val WHATSAPP_PACKAGE = "com.whatsapp"

/**
 * Sends received files to other apps through the Android share sheet.
 * If [pkg] is set, the file goes straight to that app (WhatsApp); otherwise the
 * system chooser lists every app that accepts the files.
 */
fun shareItems(ctx: Context, parts: List<Item>, pkg: String? = null) {
    val uris: List<Uri> = parts.mapNotNull { it.uri }
    if (uris.isEmpty()) {
        Toast.makeText(ctx, "Nothing to share", Toast.LENGTH_SHORT).show()
        return
    }
    val mimes = parts.map { it.mime }.distinct()
    val mime = if (mimes.size == 1) mimes[0] else "*/*"

    val intent = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
    }
    intent.type = mime
    intent.clipData = ClipData.newUri(ctx.contentResolver, "Blitz files", uris[0]).also { cd ->
        uris.drop(1).forEach { cd.addItem(ClipData.Item(it)) }
    }
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

    try {
        if (pkg != null) {
            intent.setPackage(pkg)
            ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } else {
            ctx.startActivity(Intent.createChooser(intent, "Share with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    } catch (e: ActivityNotFoundException) {
        val msg = if (pkg == WHATSAPP_PACKAGE) "WhatsApp is not installed" else "No app found to share with"
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
    }
}
