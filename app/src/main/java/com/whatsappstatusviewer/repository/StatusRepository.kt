package com.whatsappstatusviewer.repository

import android.content.Context
import android.os.Build
import android.os.Environment
import com.whatsappstatusviewer.data.StatusItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class StatusRepository(private val context: Context) {
    
    suspend fun getWhatsAppStatuses(): List<StatusItem> = withContext(Dispatchers.IO) {
        val statusItems = mutableListOf<StatusItem>()
        
        // Try different WhatsApp status directories based on Android version and WhatsApp version
        val possiblePaths = listOf(
            // WhatsApp Business
            "/Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses",
            // Regular WhatsApp (newer versions)
            "/Android/media/com.whatsapp/WhatsApp/Media/.Statuses",
            // Legacy paths
            "/WhatsApp/Media/.Statuses",
            "/WhatsApp Business/Media/.Statuses"
        )
        
        val externalStorage = Environment.getExternalStorageDirectory()
        
        for (relativePath in possiblePaths) {
            val statusDir = File(externalStorage, relativePath)
            if (statusDir.exists() && statusDir.isDirectory) {
                try {
                    val files = statusDir.listFiles { file ->
                        file.isFile && (
                            file.name.lowercase().endsWith(".jpg") ||
                            file.name.lowercase().endsWith(".jpeg") ||
                            file.name.lowercase().endsWith(".png") ||
                            file.name.lowercase().endsWith(".mp4") ||
                            file.name.lowercase().endsWith(".gif")
                        ) && !file.name.startsWith(".")
                    }
                    
                    files?.forEach { file ->
                        val isVideo = file.name.lowercase().let { name ->
                            name.endsWith(".mp4") || name.endsWith(".gif")
                        }
                        statusItems.add(
                            StatusItem(
                                file = file,
                                isVideo = isVideo,
                                dateModified = file.lastModified()
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Continue to next directory if this one fails
                    continue
                }
            }
        }
        
        // Sort by date modified (newest first)
        statusItems.sortedByDescending { it.dateModified }
    }
}