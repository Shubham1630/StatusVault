package com.whatsappstatusviewer.data

import java.io.File

data class StatusItem(
    val file: File,
    val isVideo: Boolean,
    val dateModified: Long
) {
    val name: String get() = file.name
    val path: String get() = file.absolutePath
    val size: Long get() = file.length()
}