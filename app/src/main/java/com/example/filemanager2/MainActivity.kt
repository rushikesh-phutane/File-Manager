package com.example.filemanager2

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.filemanager2.databinding.ActivityMainBinding
import com.example.filemanager2.fragment.FilesFragment
import com.example.filemanager2.util.FilesUtil
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val storageActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                loadFilesFragment(FilesUtil.getExternalStorageRootDirectory())
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        supportFragmentManager.addOnBackStackChangedListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.mainContainer)
            if (currentFragment is FilesFragment) {
                val path = currentFragment.arguments?.getString("dir_path")
                if (path != null) {
                    updateToolbarVisuals(File(path))
                }
            }
        }

        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        if (hasPermission()) {
            loadFilesFragment(FilesUtil.getExternalStorageRootDirectory())
        } else {
            requestPermission()
        }
    }

    private fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.addCategory("android.intent.category.DEFAULT")
                intent.data = Uri.parse(String.format("package:%s", applicationContext.packageName))
                storageActivityResultLauncher.launch(intent)
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                storageActivityResultLauncher.launch(intent)
            }
        } else {
            requestPermissions(
                arrayOf(
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                100
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadFilesFragment(FilesUtil.getExternalStorageRootDirectory())
            } else {
                Toast.makeText(this, "Permission Required", Toast.LENGTH_SHORT).show()
            }
        }
    }


    fun loadFilesFragment(dir: File) {
        val filesFragment = FilesFragment()
        val bundle = Bundle()
        bundle.putString("dir_path", dir.absolutePath)
        filesFragment.arguments = bundle

        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.mainContainer, filesFragment)

        val rootPath = FilesUtil.getExternalStorageRootDirectory().absolutePath
        if (dir.absolutePath != rootPath) {
            transaction.addToBackStack(null)
        }

        transaction.commit()
        updateToolbarVisuals(dir)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun updateToolbarVisuals(currentDir: File) {
        val rootPath = FilesUtil.getExternalStorageRootDirectory().absolutePath

        if (currentDir.absolutePath == rootPath) {
            binding.txtToolbarPath.text = "Internal Storage"
            supportActionBar?.setDisplayHomeAsUpEnabled(false)
        } else {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)

            val relativePath = currentDir.absolutePath.substring(rootPath.length)
            val formattedPath = "Internal Storage" + relativePath.replace("/", " > ")
            binding.txtToolbarPath.text = formattedPath
        }
    }
}