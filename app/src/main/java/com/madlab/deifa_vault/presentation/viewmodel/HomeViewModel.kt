package com.madlab.deifa_vault.presentation.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import android.media.MediaScannerConnection
import android.os.Environment
import java.io.FileInputStream

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var allMedia = listOf<File>()
    var filteredMedia = mutableStateOf<List<File>>(emptyList())
    var currentFilter = mutableStateOf("All Media")

    private val prefs = context.getSharedPreferences("VaultMetadata", Context.MODE_PRIVATE)

    init {
        loadHiddenMedia()
    }

    fun loadHiddenMedia() {
        val vaultDir = File(context.filesDir, "deifa_vault_media")
        if (!vaultDir.exists()) vaultDir.mkdirs()

        val files = vaultDir.listFiles()?.filter { it.name.endsWith(".deifa") } ?: emptyList()
        allMedia = files.sortedByDescending { it.lastModified() }
        applyFilter(currentFilter.value)
    }

    fun applyFilter(filter: String) {
        currentFilter.value = filter
        filteredMedia.value = when (filter) {
            "Images" -> allMedia.filter { isImage(it) }
            "Videos" -> allMedia.filter { isVideo(it) }
            else -> allMedia
        }
    }

    private fun isImage(file: File): Boolean {
        val name = file.name.removeSuffix(".deifa").lowercase()
        return name.run { endsWith(".jpg") || endsWith(".jpeg") || endsWith(".png") || endsWith(".webp") || endsWith(".heic") }
    }

    private fun isVideo(file: File): Boolean {
        val name = file.name.removeSuffix(".deifa").lowercase()
        return name.run { endsWith(".mp4") || endsWith(".mkv") || endsWith(".mov") || endsWith(".3gp") }
    }

    fun importMediaToVault(uris: List<Uri>) {
        viewModelScope.launch(Dispatchers.IO) {
            val vaultDir = File(context.filesDir, "deifa_vault_media")

            uris.forEach { uri ->
                try {
                    // 1. Get Physical Path using legacy PathUtil
                    val realPath = PathUtil.getPath(context, uri)
                    val originalName = if (realPath != null) File(realPath).name else "file_${System.currentTimeMillis()}"
                    val extension = getMimeType(uri) ?: "jpg"

                    // 2. Corrupt and Copy
                    val obfuscatedName = "DEIFA_${System.currentTimeMillis()}.$extension.deifa"
                    val newFile = File(vaultDir, obfuscatedName)

                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(newFile).use { output -> input.copyTo(output) }
                    }

                    // 3. Save original path metadata
                    if (realPath != null) {
                        val originalParent = File(realPath).parent
                        if (originalParent != null) {
                            prefs.edit().putString(obfuscatedName, originalParent).apply()
                        }
                    }

                    // 4. AGGRESSIVE DELETION (The Vault Method)
                    var originalDeleted = false
                    try {
                        // Attempt 1: Document Provider deletion
                        if (DocumentsContract.deleteDocument(context.contentResolver, uri)) {
                            originalDeleted = true
                        }
                    } catch (e: Exception) {
                        try {
                            // Attempt 2: Content Resolver deletion
                            if (context.contentResolver.delete(uri, null, null) > 0) {
                                originalDeleted = true
                            }
                        } catch (e2: Exception) {
                            // Attempt 3: Pure physical file wipe (Requires MANAGE_EXTERNAL_STORAGE)
                            if (realPath != null) {
                                val originalFile = File(realPath)
                                if (originalFile.exists() && originalFile.delete()) {
                                    originalDeleted = true

                                    // 🌟 CRITICAL: Tell the gallery the file is gone so it removes the ghost image!
                                    context.contentResolver.delete(
                                        MediaStore.Files.getContentUri("external"),
                                        "${MediaStore.MediaColumns.DATA} = ?",
                                        arrayOf(realPath)
                                    )
                                }
                            }
                        }
                    }

                } catch (e: Exception) { e.printStackTrace() }
            }
            viewModelScope.launch(Dispatchers.Main) { loadHiddenMedia() }
        }
    }

    fun restoreMedia(vaultFile: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val originalParentPath = prefs.getString(vaultFile.name, null)
                val targetDir = if (originalParentPath != null) {
                    File(originalParentPath).apply { if (!exists()) mkdirs() }
                } else {
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                }

                val restoredName = vaultFile.name.removeSuffix(".deifa")
                val restoredFile = File(targetDir, restoredName)

                FileInputStream(vaultFile).use { input ->
                    FileOutputStream(restoredFile).use { output ->
                        input.copyTo(output)
                    }
                }

                MediaScannerConnection.scanFile(context, arrayOf(restoredFile.absolutePath), null, null)

                if (restoredFile.exists()) {
                    vaultFile.delete()
                    prefs.edit().remove(vaultFile.name).apply()
                    viewModelScope.launch(Dispatchers.Main) { loadHiddenMedia() }
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    fun deleteMedia(file: File) {
        if (file.exists()) {
            file.delete()
            prefs.edit().remove(file.name).apply()
            loadHiddenMedia()
        }
    }

    private fun getMimeType(uri: Uri): String? {
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(context.contentResolver.getType(uri))
    }
}

// ==========================
// LEGACY PATH UTIL (Injected into ViewModel File)
// ==========================
@Suppress("SpellCheckingInspection")
object PathUtil {
    fun getPath(context: Context, uri: Uri): String? {
        if (DocumentsContract.isDocumentUri(context, uri)) {
            if (isExternalStorageDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":")
                if ("primary".equals(split[0], ignoreCase = true)) {
                    return Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                }
            } else if (isDownloadsDocument(uri)) {
                val id = DocumentsContract.getDocumentId(uri)
                if (id.startsWith("raw:")) return id.replaceFirst("raw:", "")
                return try {
                    val contentUri = android.content.ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), java.lang.Long.valueOf(id))
                    getDataColumn(context, contentUri, null, null)
                } catch (e: Exception) { null }
            } else if (isMediaDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":")
                val type = split[0]
                val contentUri: Uri? = when (type) {
                    "image" -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    "video" -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    else -> null
                }
                val selection = "_id=?"
                val selectionArgs = arrayOf(split[1])
                return getDataColumn(context, contentUri, selection, selectionArgs)
            }
        } else if ("content".equals(uri.scheme, ignoreCase = true)) {
            return getDataColumn(context, uri, null, null)
        } else if ("file".equals(uri.scheme, ignoreCase = true)) {
            return uri.path
        }
        return null
    }

    private fun getDataColumn(context: Context, uri: Uri?, selection: String?, selectionArgs: Array<String>?): String? {
        if (uri == null) return null
        var cursor: android.database.Cursor? = null
        val column = "_data"
        val projection = arrayOf(column)
        try {
            cursor = context.contentResolver.query(uri, projection, selection, selectionArgs, null)
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndexOrThrow(column)
                return cursor.getString(index)
            }
        } catch (_: Exception) {} finally { cursor?.close() }
        return null
    }

    private fun isExternalStorageDocument(uri: Uri) = "com.android.externalstorage.documents" == uri.authority
    private fun isDownloadsDocument(uri: Uri) = "com.android.providers.downloads.documents" == uri.authority
    private fun isMediaDocument(uri: Uri) = "com.android.providers.media.documents" == uri.authority
}