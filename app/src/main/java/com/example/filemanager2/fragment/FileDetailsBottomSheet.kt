package com.example.filemanager2.fragment

import android.os.Bundle
import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.filemanager2.databinding.BottomSheetFileDetailsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileDetailsBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFileDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFileDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val path = arguments?.getString("path") ?: return
        val file = File(path)

        binding.lblFileName.text = file.name
        binding.lblPath.text = file.absolutePath

        if (file.isDirectory) {
            val items = file.listFiles()?.size ?: 0
            binding.lblSize.text = "$items items"
        } else {
            binding.lblSize.text = Formatter.formatShortFileSize(requireContext(), file.length())
        }

        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        binding.lblDate.text = sdf.format(Date(file.lastModified()))
    }

}