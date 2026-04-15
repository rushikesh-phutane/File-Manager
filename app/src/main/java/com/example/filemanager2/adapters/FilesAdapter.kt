package com.example.filemanager2.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.filemanager2.R
import com.example.filemanager2.databinding.FileViewBinding
import com.example.filemanager2.util.FileView
import java.io.File

class FilesAdapter(
    private val dirPath: String,
    private val fileView: FileView
) : RecyclerView.Adapter<FilesAdapter.FileViewHolder>() {

    interface OnFileClickListener {
        fun onFileClick(file: File)
        fun onInfoClick(file: File)
    }

    var onFileClickListener: OnFileClickListener? = null
    private var files: Array<File> = File(dirPath).listFiles() ?: arrayOf()

    inner class FileViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = FileViewBinding.bind(view)

        init {
            binding.root.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        onFileClickListener?.onFileClick(files[adapterPosition])
                    }
                }
            })

            // 2. Replace Lambda for Button Click
            binding.btnInfo.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        onFileClickListener?.onInfoClick(files[adapterPosition])
                    }
                }
            })
        }
    }

    override fun getItemCount(): Int {
        return files.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.file_view, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = files[position]

        holder.binding.txtFileName.text = file.name
        fileView.setFileIcon(file, holder.binding.imgFile)

        if (file.isDirectory) {
            val list = file.listFiles()
            val count = list?.size ?: 0
            holder.binding.txtFileCount.text = "$count items"
            holder.binding.txtFileCount.visibility = View.VISIBLE
        } else {
            holder.binding.txtFileCount.visibility = View.GONE
        }

        holder.binding.btnInfo.visibility = View.GONE
    }
}