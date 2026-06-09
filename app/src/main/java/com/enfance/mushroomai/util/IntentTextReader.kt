package com.enfance.mushroomai.util

import android.content.ClipData
import android.content.Intent
import androidx.core.text.HtmlCompat

/**
 * 他アプリから受け取ったテキストをできるだけ全文取得する。
 * EXTRA_TEXT だけだと先頭1行の要約しか入っていない共有 Intent があるため、
 * ClipData と HTML 版も順に参照する。
 */
object IntentTextReader {

    fun read(intent: Intent?): String {
        if (intent == null) return ""

        return when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> readProcessText(intent)
            Intent.ACTION_SEND -> readSendText(intent)
            else -> ""
        }
    }

    private fun readProcessText(intent: Intent): String {
        return intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
            ?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: readClipDataText(intent.clipData)
            .orEmpty()
    }

    private fun readSendText(intent: Intent): String {
        readClipDataText(intent.clipData)?.let { return it }

        intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            ?.toString()
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        intent.getStringExtra(Intent.EXTRA_TEXT)
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        intent.getStringExtra(Intent.EXTRA_HTML_TEXT)
            ?.takeIf { it.isNotBlank() }
            ?.let { return htmlToPlainText(it) }

        return ""
    }

    private fun readClipDataText(clipData: ClipData?): String? {
        if (clipData == null || clipData.itemCount == 0) return null

        val parts = buildList {
            for (index in 0 until clipData.itemCount) {
                val item = clipData.getItemAt(index)
                val text = item.text?.toString()?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    add(text)
                } else {
                    item.htmlText?.takeIf { it.isNotBlank() }?.let { html ->
                        add(htmlToPlainText(html))
                    }
                }
            }
        }

        return parts.joinToString("\n").takeIf { it.isNotBlank() }
    }

    private fun htmlToPlainText(html: String): String =
        HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace('\u00A0', ' ')
            .trimEnd()
}
