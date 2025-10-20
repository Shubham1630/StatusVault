package com.example.statusviewer.data

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import com.example.statusviewer.storage.StorageAccessManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StatusRepository(private val context: Context) {

    // WhatsApp status path for classic storage (Android < 10) or legacy access
    private val classicStatusPaths = listOf(
        "/WhatsApp/Media/.Statuses",
        "/Android/media/com.whatsapp/WhatsApp/Media/.Statuses",
        "/Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses"
    )

    suspend fun loadStatuses(): List<StatusItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<StatusItem>()

        // Prefer user-granted SAF persisted trees (Android 10+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            results += queryPersistedTrees()
            if (results.isEmpty()) {
                // Fallback to best-effort crawling known tree locations (may fail without grant)
                results += queryDocumentTrees()
            }
        }

        // As a fallback, attempt MediaStore query for images/videos under WhatsApp packages
        results += queryMediaStore()

        results
            .distinctBy { it.uri }
            .sortedByDescending { it.lastModified }
    }

    private fun queryPersistedTrees(): List<StatusItem> {
        val storage = StorageAccessManager(context)
        val trees = storage.getPersistedTrees()
        if (trees.isEmpty()) return emptyList()

        val cr = context.contentResolver
        val collected = mutableListOf<StatusItem>()
        for (tree in trees) {
            try {
                val docId = DocumentsContract.getTreeDocumentId(tree)
                val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
                collected += crawlForStatuses(cr, children)
            } catch (_: Throwable) {
            }
        }
        return collected
    }

    private fun queryDocumentTrees(): List<StatusItem> {
        val candidates = listOf(
            // Typical primary storage path trees
            "content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fmedia%2Fcom.whatsapp",
            "content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fmedia%2Fcom.whatsapp.w4b",
        ).map(Uri::parse)

        val collected = mutableListOf<StatusItem>()
        for (tree in candidates) {
            collected += collectFromTree(tree)
        }
        return collected
    }

    private fun crawlForStatuses(cr: ContentResolver, childrenUri: Uri): List<StatusItem> {
        val collected = mutableListOf<StatusItem>()
        val stack = ArrayDeque<Uri>()
        stack.add(childrenUri)
        var depth = 0
        val maxDepth = 6
        while (stack.isNotEmpty() && depth <= maxDepth) {
            depth++
            val current = stack.removeFirst()
            var cursor: Cursor? = null
            try {
                cursor = cr.query(
                    current,
                    arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE,
                        DocumentsContract.Document.COLUMN_LAST_MODIFIED
                    ),
                    null,
                    null,
                    null
                )
                while (cursor != null && cursor.moveToNext()) {
                    val docId = cursor.getString(0)
                    val name = cursor.getString(1)
                    val mime = cursor.getString(2)
                    val lastMod = cursor.getLong(3)
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(current, docId)

                    val isDir = DocumentsContract.Document.MIME_TYPE_DIR == mime
                    if (isDir) {
                        if (name == ".Statuses") {
                            // Read files inside .Statuses
                            val files = DocumentsContract.buildChildDocumentsUriUsingTree(current, docId)
                            collected += readFilesInStatuses(cr, files)
                        } else {
                            val deeper = DocumentsContract.buildChildDocumentsUriUsingTree(current, docId)
                            stack.add(deeper)
                        }
                    }
                }
            } catch (_: Throwable) {
            } finally {
                cursor?.close()
            }
        }
        return collected
    }

    private fun readFilesInStatuses(cr: ContentResolver, childrenUri: Uri): List<StatusItem> {
        val list = mutableListOf<StatusItem>()
        var cursor: Cursor? = null
        try {
            cursor = cr.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED
                ),
                null,
                null,
                null
            )
            while (cursor != null && cursor.moveToNext()) {
                val docId = cursor.getString(0)
                val name = cursor.getString(1)
                val mime = cursor.getString(2)
                val lastMod = cursor.getLong(3)
                val docUri = DocumentsContract.buildDocumentUriUsingTree(childrenUri, docId)
                val isVideo = mime.startsWith("video") || name.endsWith(".mp4", true)
                list += StatusItem(uri = docUri, isVideo = isVideo, displayName = name, lastModified = lastMod)
            }
        } catch (_: Throwable) {
        } finally {
            cursor?.close()
        }
        return list
    }

    private fun queryMediaStore(): List<StatusItem> {
        val cr = context.contentResolver
        val results = mutableListOf<StatusItem>()

        fun query(uri: Uri, projection: Array<String>, selection: String?, selectionArgs: Array<String>?, isVideo: Boolean) {
            var cursor: Cursor? = null
            try {
                cursor = cr.query(uri, projection, selection, selectionArgs, null)
                val idIndex = cursor?.getColumnIndexOrThrow(MediaStore.MediaColumns._ID) ?: -1
                val nameIndex = cursor?.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME) ?: -1
                val dateIndex = cursor?.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED) ?: -1
                while (cursor != null && cursor.moveToNext()) {
                    val id = cursor.getLong(idIndex)
                    val name = if (nameIndex >= 0) cursor.getString(nameIndex) else null
                    val lastMod = if (dateIndex >= 0) cursor.getLong(dateIndex) * 1000
                    else 0L
                    val contentUri = if (isVideo) {
                        Uri.withAppendedPath(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id.toString())
                    } else {
                        Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString())
                    }
                    results += StatusItem(contentUri, isVideo, name, lastMod)
                }
            } catch (_: Throwable) {
            } finally {
                cursor?.close()
            }
        }

        // Filter by paths containing WhatsApp and .Statuses when possible
        // Not all devices expose RELATIVE_PATH; use DISPLAY_NAME as a weak hint
        val baseSelection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
        } else {
            null
        }
        val args = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) arrayOf("%WhatsApp%Statuses%") else null

        query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_MODIFIED,
                MediaStore.Images.Media.RELATIVE_PATH
            ),
            baseSelection,
            args,
            isVideo = false
        )

        query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.RELATIVE_PATH
            ),
            baseSelection,
            args,
            isVideo = true
        )

        return results
    }

    private fun collectFromTree(treeUri: Uri): List<StatusItem> {
        val result = mutableListOf<StatusItem>()
        return try {
            val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
            val queue: ArrayDeque<DocumentFile> = ArrayDeque()
            queue.add(root)
            var depth = 0
            val maxDepth = 8
            while (queue.isNotEmpty() && depth <= maxDepth) {
                depth++
                val current = queue.removeFirst()
                if (current.isDirectory) {
                    if (current.name == ".Statuses") {
                        current.listFiles().forEach { file ->
                            if (file.isFile) {
                                val name = file.name
                                val mime = file.type ?: ""
                                val isVideo = mime.startsWith("video") || (name?.endsWith(".mp4", true) == true)
                                result += StatusItem(
                                    uri = file.uri,
                                    isVideo = isVideo,
                                    displayName = name,
                                    lastModified = file.lastModified()
                                )
                            }
                        }
                    } else {
                        current.listFiles().forEach { child ->
                            if (child.isDirectory) queue.add(child)
                        }
                    }
                }
            }
            result
        } catch (_: Throwable) {
            emptyList()
        }
    }
}
