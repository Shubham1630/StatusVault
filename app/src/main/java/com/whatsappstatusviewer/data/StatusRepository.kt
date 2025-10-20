package com.whatsappstatusviewer.data

import android.content.Context
import android.os.Environment
import com.whatsappstatusviewer.domain.StatusItem
import java.io.File

class StatusRepository(private val context: Context) {
    
    private val whatsappStatusPath = File(
        Environment.getExternalStorageDirectory(),
        "Android/media/com.whatsapp/WhatsApp/Media/.Statuses"
    )
    
    fun getStatusItems(): List<StatusItem> {
        if (!whatsappStatusPath.exists() || !whatsappStatusPath.isDirectory) {
            return emptyList()
        }
        
        val statusFiles = whatsappStatusPath.listFiles()?.filter { file ->
            file.isFile && (isImageFile(file) || isVideoFile(file))
        } ?: return emptyList()
        
        return statusFiles.map { file ->
            StatusItem(
                file = file,
                isVideo = isVideoFile(file),
                name = file.name,
                size = file.length(),
                lastModified = file.lastModified()
            )
        }.sortedByDescending { it.lastModified }
    }
    
    private fun isImageFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        return extension in listOf("jpg", "jpeg", "png", "gif", "webp")
    }
    
    private fun isVideoFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        return extension in listOf("mp4", "3gp", "mkv", "webm")
    }
}
