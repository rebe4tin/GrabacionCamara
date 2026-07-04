package com.uth.aplicaciongrabacioncamara

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VideoGalleryAdapter(
    private var videoPaths: List<String>,
    private val onItemClick: (String) -> Unit,
    private val onItemLongClick: (String) -> Unit
) : RecyclerView.Adapter<VideoGalleryAdapter.VideoViewHolder>() {

    class VideoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvVideoLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val path = videoPaths[position]
        holder.tvLabel.text = "Video ${position + 1}"
        holder.itemView.setOnClickListener { onItemClick(path) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(path)
            true
        }
    }

    override fun getItemCount() = videoPaths.size

    fun updateData(newPaths: List<String>) {
        videoPaths = newPaths
        notifyDataSetChanged()
    }
}