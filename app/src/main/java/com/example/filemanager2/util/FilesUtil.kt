package com.example.filemanager2.util

import android.os.Environment
import java.io.File

class FilesUtil {
    companion object {
        fun getExternalStorageRootDirectory(): File {
            return Environment.getExternalStorageDirectory()
        }
    }
}
