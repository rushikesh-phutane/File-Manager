package com.example.filemanager2.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.filemanager2.MainActivity
import com.example.filemanager2.adapters.FilesAdapter
import com.example.filemanager2.databinding.FilesFragmentBinding
import com.example.filemanager2.util.FileView
import com.example.filemanager2.util.SwipeHelper
import java.io.File

class FilesFragment : Fragment(), FileView.FileViewCallback {

    private lateinit var binding: FilesFragmentBinding
    private var dirPath: String? = null
    private lateinit var filesAdapter: FilesAdapter
    private lateinit var fileView: FileView
    private var fileList: Array<File>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FilesFragmentBinding.inflate(inflater, container, false)
        fileView = FileView(requireContext(), this)

        extractInput()
        initViews()
        initListeners()
        setupSwipeButton()

        return binding.root
    }

    private fun extractInput() {
        dirPath = arguments?.getString("dir_path")
        if (dirPath != null) {
            fileList = File(dirPath!!).listFiles()
        }
    }

    private fun initViews() {
        filesAdapter = FilesAdapter(dirPath ?: "", fileView)
        binding.recyclerFiles.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerFiles.adapter = filesAdapter
    }

    private fun initListeners() {
        filesAdapter.onFileClickListener = FileClickListener()
    }

    override fun onFolderClicked(folder: File) {
        val activity = activity
        if (activity is MainActivity) {
            activity.loadFilesFragment(folder)
        }
    }

    private fun setupSwipeButton() {
        val mySwipeHelper = FileListSwipeHelper(requireContext(), binding.recyclerFiles)
    }

    private fun showFileDetails(file: File) {
        val sheet = FileDetailsBottomSheet()
        val bundle = Bundle()
        bundle.putString("path", file.absolutePath)
        sheet.arguments = bundle
        sheet.show(parentFragmentManager, "FileDetails")
    }

    private inner class FileClickListener : FilesAdapter.OnFileClickListener {
        override fun onFileClick(file: File) {
            fileView.handleFileClick(file)
        }

        override fun onInfoClick(file: File) {
        }
    }

    private inner class FileListSwipeHelper(context: android.content.Context, recyclerView: RecyclerView)
        : SwipeHelper(context, recyclerView) {

        override fun instantiateUnderlayButton(
            viewHolder: RecyclerView.ViewHolder,
            underlayButtons: MutableList<UnderlayButton>
        ) {
            val infoButton = UnderlayButton(
                requireContext(),
                android.R.drawable.ic_menu_info_details,
                Color.parseColor("#808080"),
                InfoButtonClickListener()
            )
            underlayButtons.add(infoButton)
        }
    }

    private inner class InfoButtonClickListener : SwipeHelper.UnderlayButtonClickListener {
        override fun onClick(pos: Int) {
            val files = fileList
            if (files != null && pos < files.size) {
                showFileDetails(files[pos])
            }
            filesAdapter.notifyItemChanged(pos)
        }
    }
}