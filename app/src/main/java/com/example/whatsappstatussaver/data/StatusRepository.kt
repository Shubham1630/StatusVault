package com.example.whatsappstatussaver.data

import android.content.Context
import android.os.Build
import android.os.Environment
import java.io.File

class StatusRepository(private val context: Context) {
    
    /**
     * Fetches WhatsApp statuses from local storage
     * Handles different Android versions and WhatsApp paths
     */
    fun fetchStatuses(): List<StatusItem> {
        val statusList = mutableListOf<StatusItem>()
        
        // Try different WhatsApp status paths
        val paths = listOf(
            // WhatsApp standard path
            "${Environment.getExternalStorageDirectory()}/Android/media/com.whatsapp/WhatsApp/Media/.Statuses",
            // WhatsApp Business path
            "${Environment.getExternalStorageDirectory()}/Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses",
            // Legacy paths (Android 10 and below)
            "${Environment.getExternalStorageDirectory()}/WhatsApp/Media/.Statuses",
            "${Environment.getExternalStorageDirectory()}/WhatsApp Business/Media/.Statuses"
        )
        
        for (path in paths) {
            val statusDir = File(path)
            if (statusDir.exists() && statusDir.isDirectory) {
                statusDir.listFiles()?.forEach { file ->
                    if (file.isFile && !file.name.startsWith(".nomedia")) {
                        val isVideo = file.extension.lowercase() in listOf("mp4", "mkv", "avi", "mov", "3gp")
                        val isImage = file.extension.lowercase() in listOf("jpg", "jpeg", "png", "gif", "webp")
                        
                        if (isVideo || isImage) {
                            statusList.add(
                                StatusItem(
                                    filePath = file.absolutePath,
                                    isVideo = isVideo,
                                    timestamp = file.lastModified()
                                )
                            )
                        }
                    }
                }
            }
        }
        
        // Sort by timestamp (newest first)
        return statusList.sortedByDescending { it.timestamp }
    }
}
