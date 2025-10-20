package com.statusviewer.app.data.repository

import android.os.Build
import android.os.Environment
import com.statusviewer.app.data.model.Status
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File

class StatusRepository {
    
    companion object {
        private const val WHATSAPP_STATUS_FOLDER_11 = "Android/media/com.whatsapp/WhatsApp/Media/.Statuses"
        private const val WHATSAPP_STATUS_FOLDER = "WhatsApp/Media/.Statuses"
        private const val WHATSAPP_BUSINESS_STATUS_FOLDER_11 = "Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses"
        private const val WHATSAPP_BUSINESS_STATUS_FOLDER = "WhatsApp Business/Media/.Statuses"
    }
    
    fun getStatuses(): Flow<List<Status>> = flow {
        val statuses = mutableListOf<Status>()
        
        withContext(Dispatchers.IO) {
            val statusDirectories = getStatusDirectories()
            
            statusDirectories.forEach { directory ->
                if (directory.exists() && directory.isDirectory) {
                    directory.listFiles()?.forEach { file ->
                        if (isValidStatusFile(file)) {
                            statuses.add(
                                Status(
                                    file = file,
                                    isVideo = isVideoFile(file),
                                    timestamp = file.lastModified()
                                )
                            )
                        }
                    }
                }
            }
            
            // Sort by timestamp (newest first)
            statuses.sortByDescending { it.timestamp }
        }
        
        emit(statuses)
    }
    
    private fun getStatusDirectories(): List<File> {
        val directories = mutableListOf<File>()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ uses scoped storage
            val externalStorage = Environment.getExternalStorageDirectory()
            directories.add(File(externalStorage, WHATSAPP_STATUS_FOLDER_11))
            directories.add(File(externalStorage, WHATSAPP_BUSINESS_STATUS_FOLDER_11))
        } else {
            // Android 10 and below
            val externalStorage = Environment.getExternalStorageDirectory()
            directories.add(File(externalStorage, WHATSAPP_STATUS_FOLDER))
            directories.add(File(externalStorage, WHATSAPP_BUSINESS_STATUS_FOLDER))
        }
        
        return directories
    }
    
    private fun isValidStatusFile(file: File): Boolean {
        if (!file.isFile) return false
        
        val fileName = file.name.lowercase()
        return (fileName.endsWith(".jpg") || 
                fileName.endsWith(".jpeg") || 
                fileName.endsWith(".png") || 
                fileName.endsWith(".gif") || 
                fileName.endsWith(".mp4") || 
                fileName.endsWith(".3gp") || 
                fileName.endsWith(".webm")) &&
                !fileName.startsWith(".")
    }
    
    private fun isVideoFile(file: File): Boolean {
        val fileName = file.name.lowercase()
        return fileName.endsWith(".mp4") || 
               fileName.endsWith(".3gp") || 
               fileName.endsWith(".webm")
    }
}