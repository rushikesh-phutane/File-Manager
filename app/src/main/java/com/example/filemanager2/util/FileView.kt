package com.example.filemanager2.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.filemanager2.R
import java.io.File
import java.util.Locale

class FileView(
    private val context: Context,
    private val callback: FileViewCallback
) {

    interface FileViewCallback {
        fun onFolderClicked(folder: File)
    }

    fun setFileIcon(file: File, imageView: ImageView) {
        Glide.with(context).clear(imageView)

        if (file.isDirectory) {
            imageView.setImageResource(R.drawable.ic_folder)
            return
        }

        val name = file.name.lowercase(Locale.ROOT)

        if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") ||
            name.endsWith(".gif") || name.endsWith(".webp") || name.endsWith(".bmp") ||
            name.endsWith(".heic") || name.endsWith(".dng") || name.endsWith(".svg")) {

            Glide.with(context)
                .load(file)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .centerCrop()
                .into(imageView)
        }
        else if (name.endsWith(".mp4") || name.endsWith(".mkv") || name.endsWith(".webm") ||
            name.endsWith(".avi") || name.endsWith(".3gp") || name.endsWith(".mov") ||
            name.endsWith(".flv") || name.endsWith(".wmv") || name.endsWith(".ts") || name.endsWith(".m4v")) {

            Glide.with(context)
                .load(file)
                .placeholder(R.drawable.ic_video)
                .error(R.drawable.ic_video)
                .centerCrop()
                .into(imageView)
        }
        else if (name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".aac") ||
            name.endsWith(".flac") || name.endsWith(".m4a") || name.endsWith(".ogg") ||
            name.endsWith(".amr") || name.endsWith(".wma") || name.endsWith(".mid") || name.endsWith(".opus")) {
            imageView.setImageResource(R.drawable.ic_music)
        }
        else if (name.endsWith(".apk") || name.endsWith(".aab") || name.endsWith(".xapk")) {
            imageView.setImageResource(R.drawable.ic_apk)
        }
        else if (name.endsWith(".zip") || name.endsWith(".rar") || name.endsWith(".7z") ||
            name.endsWith(".tar") || name.endsWith(".gz") || name.endsWith(".bz2") ||
            name.endsWith(".iso") || name.endsWith(".xz")) {
            imageView.setImageResource(R.drawable.ic_zip)
        }
        else if (name.endsWith(".pdf")) {
            imageView.setImageResource(R.drawable.ic_pdf)
        }
        else if (name.endsWith(".doc") || name.endsWith(".docx") || name.endsWith(".rtf") || name.endsWith(".dotx")) {
            imageView.setImageResource(R.drawable.ic_doc)
        }
        else if (name.endsWith(".xls") || name.endsWith(".xlsx") || name.endsWith(".csv") || name.endsWith(".tsv") || name.endsWith(".ods")) {
            imageView.setImageResource(R.drawable.ic_xls)
        }
        else if (name.endsWith(".ppt") || name.endsWith(".pptx") || name.endsWith(".pps") || name.endsWith(".ppsx") || name.endsWith(".odp")) {
            imageView.setImageResource(R.drawable.ic_ppt)
        }
        else if (name.endsWith(".txt") || name.endsWith(".log") || name.endsWith(".md") ||
            name.endsWith(".xml") || name.endsWith(".json") || name.endsWith(".html") ||
            name.endsWith(".htm") || name.endsWith(".css") || name.endsWith(".js") ||
            name.endsWith(".java") || name.endsWith(".kt") || name.endsWith(".php") ||
            name.endsWith(".py") || name.endsWith(".c") || name.endsWith(".cpp")) {
            imageView.setImageResource(R.drawable.ic_txt)
        }
        else {
            imageView.setImageResource(R.drawable.ic_file)
        }
    }

    fun handleFileClick(file: File) {
        if (file.isDirectory) {
            callback.onFolderClicked(file)
            return
        }

        val name = file.name.lowercase(Locale.ROOT)
        var mimeType = "*/*"


        if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif") || name.endsWith(".webp") || name.endsWith(".bmp") || name.endsWith(".heic")) {
            mimeType = "image/*"
        }
        else if (name.endsWith(".mp4") || name.endsWith(".mkv") || name.endsWith(".webm") || name.endsWith(".avi") || name.endsWith(".mov") || name.endsWith(".3gp") || name.endsWith(".flv")) {
            mimeType = "video/*"
        }
        else if (name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".aac") || name.endsWith(".flac") || name.endsWith(".ogg") || name.endsWith(".m4a") || name.endsWith(".amr")) {
            mimeType = "audio/*"
        }
        else if (name.endsWith(".pdf")) mimeType = "application/pdf"
        else if (name.endsWith(".doc") || name.endsWith(".docx")) mimeType = "application/msword" // Or "application/vnd.openxmlformats-officedocument.wordprocessingml.document" for docx specifically, but msword often works for both.
        else if (name.endsWith(".xls") || name.endsWith(".xlsx") || name.endsWith(".csv")) mimeType = "application/vnd.ms-excel"
        else if (name.endsWith(".ppt") || name.endsWith(".pptx")) mimeType = "application/vnd.ms-powerpoint"
        else if (name.endsWith(".txt") || name.endsWith(".log") || name.endsWith(".md") || name.endsWith(".json") || name.endsWith(".xml") || name.endsWith(".html") || name.endsWith(".java") || name.endsWith(".kt")) {
            mimeType = "text/*"
        }
        else if (name.endsWith(".zip") || name.endsWith(".rar") || name.endsWith(".7z") || name.endsWith(".tar") || name.endsWith(".gz")) {
            mimeType = "application/zip"
        }
        else if (name.endsWith(".apk")) {
            mimeType = "application/vnd.android.package-archive"
        }
        else if (name.endsWith(".vcf")) {
            mimeType = "text/x-vcard"
        }
        else {
            mimeType = getMimeType(file)
        }

        openIntent(file, mimeType)
    }

    private fun openIntent(file: File, mimeType: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)

            val authority = context.packageName + ".provider"
            val uri = FileProvider.getUriForFile(context, authority, file)

            intent.setDataAndType(uri, mimeType)

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION) // Added for compatibility

            val chooser = Intent.createChooser(intent, "Open with")

            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            context.startActivity(chooser)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun getMimeType(file: File): String {
        val ext = MimeTypeMap.getFileExtensionFromUrl(file.absolutePath)
        if (ext != null) {
            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.lowercase(Locale.ROOT))
            if (mime != null) return mime
        }
        return "*/*"
    }
}