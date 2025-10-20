package com.statusviewer.app.data.model

import java.io.File

data class Status(
    val file: File,
    val isVideo: Boolean,
    val timestamp: Long
)