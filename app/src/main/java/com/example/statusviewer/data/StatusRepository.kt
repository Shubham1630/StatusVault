package com.example.statusviewer.data

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class StatusRepository {
    companion object {
        // Default WhatsApp Statuses directory names
        private const val LEGACY_STATUS_DIR = "/WhatsApp/Media/.Statuses"
        private const val WHATSAPP_STATUS_DIR = "Android/media/com.whatsapp/WhatsApp/Media/.Statuses"
        private const val WHATSAPP_BUSINESS_STATUS_DIR = "Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses"
    }

    suspend fun loadStatuses(
        context: Context,
        persistedTreeUri: Uri?,
        legacyPermissionGranted: Boolean
    ): List<StatusItem> = withContext(Dispatchers.IO) {
        return@withContext when {
            Build.VERSION.SDK_INT >= 29 -> {
                // Use SAF tree if provided; otherwise try to discover public directories
                val result = mutableListOf<StatusItem>()
                if (persistedTreeUri != null) {
                    result += readTree(context, persistedTreeUri)
                }
                if (result.isEmpty()) {
                    // Try to discover default WhatsApp locations via SAF using public tree docs
                    val candidates = listOf(
                        "content://com.android.externalstorage.documents/tree/primary%3A$WHATSAPP_STATUS_DIR",
                        "content://com.android.externalstorage.documents/tree/primary%3A$WHATSAPP_BUSINESS_STATUS_DIR"
                    )
                    candidates.forEach { treeStr ->
                        runCatching { readTree(context, Uri.parse(treeStr)) }.onSuccess { result += it }
                    }
                }
                result.distinctBy { it.uri }.sortedByDescending { it.lastModified }
            }
            else -> {
                // For <29, if permission granted, read directly from filesystem
                if (!legacyPermissionGranted) return@withContext emptyList()
                val base = Environment.getExternalStorageDirectory().absolutePath
                val fsCandidates = listOf(
                    File(base + LEGACY_STATUS_DIR),
                    File(base + "/WhatsApp Business/Media/.Statuses")
                )
                fsCandidates.flatMap { dir ->
                    loadFromDirectory(dir)
                }.distinctBy { it.uri }.sortedByDescending { it.lastModified }
            }
        }
    }

    private fun readTree(context: Context, treeUri: Uri): List<StatusItem> {
        val contentResolver = context.contentResolver
        // Ensure it's a tree URI; if not, try to convert
        val tree = if (DocumentsContract.isTreeUri(treeUri)) treeUri else {
            DocumentsContract.buildTreeDocumentUri(treeUri.authority, DocumentsContract.getTreeDocumentId(treeUri))
        }
        val treeDoc = DocumentFile.fromTreeUri(context, tree) ?: return emptyList()
        if (!treeDoc.exists() || !treeDoc.isDirectory) return emptyList()
        val items = mutableListOf<StatusItem>()
        treeDoc.listFiles().forEach { file ->
            if (!file.isFile) return@forEach
            val name = file.name ?: ""
            val isVideo = name.endsWith(".mp4", true) || name.endsWith(".3gp", true) || name.endsWith(".mkv", true)
            val isImage = name.endsWith(".jpg", true) || name.endsWith(".jpeg", true) || name.endsWith(".png", true) || name.endsWith(".webp", true)
            if (!isVideo && !isImage) return@forEach
            val lastModified = file.lastModified()
            val uri = file.uri
            items += StatusItem(uri = uri, displayName = name, isVideo = isVideo, lastModified = lastModified)
        }
        return items
    }

    private fun loadFromDirectory(directory: File): List<StatusItem> {
        if (!directory.exists() || !directory.isDirectory) return emptyList()
        val items = mutableListOf<StatusItem>()
        directory.listFiles()?.forEach { file ->
            if (!file.isFile) return@forEach
            val name = file.name
            val isVideo = name.endsWith(".mp4", true) || name.endsWith(".3gp", true) || name.endsWith(".mkv", true)
            val isImage = name.endsWith(".jpg", true) || name.endsWith(".jpeg", true) || name.endsWith(".png", true) || name.endsWith(".webp", true)
            if (!isVideo && !isImage) return@forEach
            val uri = Uri.fromFile(file)
            items += StatusItem(uri = uri, displayName = name, isVideo = isVideo, lastModified = file.lastModified())
        }
        return items
    }
}
