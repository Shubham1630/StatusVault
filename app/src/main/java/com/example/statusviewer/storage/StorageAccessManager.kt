package com.example.statusviewer.storage

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

class StorageAccessManager(private val context: Context) {
    fun hasPersistedTreeAccess(): Boolean {
        val perms = context.contentResolver.persistedUriPermissions
        return perms.any { it.isReadPermission }
    }

    fun getPersistedTrees(): List<Uri> {
        return context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri }
    }

    fun getInitialUriCandidates(): List<Uri> {
        // These are only hints for the picker UI
        return listOf(
            Uri.parse("content://com.android.externalstorage.documents/document/primary%3AAndroid%2Fmedia%2Fcom.whatsapp"),
            Uri.parse("content://com.android.externalstorage.documents/document/primary%3AAndroid%2Fmedia%2Fcom.whatsapp.w4b")
        )
    }
}
