package com.whatsappstatusviewer.domain

import java.io.File

data class StatusItem(
    val file: File,
    val isVideo: Boolean,
    val name: String,
    val size: Long,
    val lastModified: Long
)
