package com.example.statusviewer.data

import android.net.Uri

data class StatusItem(
    val uri: Uri,
    val isVideo: Boolean,
    val displayName: String? = null,
    val lastModified: Long = 0L,
)
