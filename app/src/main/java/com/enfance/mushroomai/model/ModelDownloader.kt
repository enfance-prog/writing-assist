package com.enfance.mushroomai.model

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class ModelDownloader(private val context: Context) {

    private val repository = ModelRepository(context)

    suspend fun download(
        entry: ModelEntry,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ) = withContext(Dispatchers.IO) {
        val url = entry.downloadUrl
            ?: throw IllegalStateException("このモデルはアプリ内ダウンロードに対応していません")

        val destFile = repository.modelFile(entry)
        destFile.parentFile?.mkdirs()

        val tmpFile = File(destFile.parentFile, "${destFile.name}.part")
        var startByte = if (tmpFile.exists()) tmpFile.length() else 0L

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            if (startByte > 0L) {
                setRequestProperty("Range", "bytes=$startByte-")
            }
        }

        try {
            connection.connect()
            val responseCode = connection.responseCode
            if (responseCode !in setOf(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_PARTIAL)) {
                throw IllegalStateException("ダウンロードに失敗しました (HTTP $responseCode)")
            }

            if (responseCode == HttpURLConnection.HTTP_OK) {
                startByte = 0L
                tmpFile.delete()
            }

            val contentLength = connection.contentLengthLong.takeIf { it > 0L }
            val totalBytes = when {
                contentLength != null && startByte > 0L -> startByte + contentLength
                contentLength != null -> contentLength
                destFile.exists() -> destFile.length()
                else -> null
            }

            var downloaded = startByte
            onProgress(downloaded, totalBytes)

            connection.inputStream.use { input ->
                FileOutputStream(tmpFile, startByte > 0L).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, totalBytes)
                    }
                    output.fd.sync()
                }
            }

            if (destFile.exists()) destFile.delete()
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }
        } finally {
            connection.disconnect()
        }
    }
}
