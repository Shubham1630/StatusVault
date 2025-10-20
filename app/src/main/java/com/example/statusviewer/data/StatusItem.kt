package com.example.statusviewer.data

import android.net.Uri

data class StatusItem(
    val uri: Uri,
    val displayName: String,
    val isVideo: Boolean,
    val lastModified: Long
)
