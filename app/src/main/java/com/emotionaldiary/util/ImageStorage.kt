package com.emotionaldiary.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object ImageStorage {

    suspend fun copyToInternalDir(context: Context, source: Uri?, entryId: String): String? =
        withContext(Dispatchers.IO) {
            if (source == null) return@withContext null
            val dir = File(context.filesDir, "diary_images").apply { mkdirs() }
            val dest = File(dir, "$entryId.jpg")
            context.contentResolver.openInputStream(source)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            dest.absolutePath
        }

    fun newEntryId(): String = UUID.randomUUID().toString()
}
