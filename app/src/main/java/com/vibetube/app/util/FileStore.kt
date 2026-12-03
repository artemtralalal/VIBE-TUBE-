package com.vibetube.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object FileStore {
    fun import(context: Context, uri: Uri, folder: String, extHint: String? = null): String {
        val dir = File(context.filesDir, folder).apply { mkdirs() }
        val name = "${UUID.randomUUID()}${extHint?.let { ".$it" } ?: ""}"
        val out = File(dir, name)
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Cannot open uri" }
            out.outputStream().use { output -> input.copyTo(output) }
        }
        return Uri.fromFile(out).toString()
    }

    fun importMedia(context: Context, uri: Uri, folder: String): String {
        val mime = context.contentResolver.getType(uri)
        val ext = when {
            mime?.contains("mp4") == true -> "mp4"
            mime?.contains("webm") == true -> "webm"
            mime?.contains("mp3") == true -> "mp3"
            mime?.contains("aac") == true -> "aac"
            mime?.contains("wav") == true -> "wav"
            mime?.contains("png") == true -> "png"
            mime?.contains("jpeg") == true || mime?.contains("jpg") == true -> "jpg"
            else -> null
        }
        return import(context, uri, folder, ext)
    }
}
