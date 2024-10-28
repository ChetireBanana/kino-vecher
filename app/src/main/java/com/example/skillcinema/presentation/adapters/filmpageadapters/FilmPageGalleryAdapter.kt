package com.example.skillcinema.presentation.adapters.filmpageadapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.skillcinema.data.models.Images
import com.example.skillcinema.databinding.ItemSceneBinding

class FilmPageGalleryAdapter(
    private val onItemClick: (Images) -> Unit
) : RecyclerView.Adapter<FilmPageGalleryViewHolder>() {

    private var data: MutableList<Images> = mutableListOf()
    private var maxSizeApplied = false
    private var maxSize = 0

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: List<Images>) {
        this.data = data.toMutableList()
        notifyDataSetChanged()
    }

    fun setMaxSize(maxSize: Int) {
        this.maxSizeApplied = true
        this.maxSize = maxSize
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmPageGalleryViewHolder {
        return FilmPageGalleryViewHolder(
            ItemSceneBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return if (maxSizeApplied) {
            if (data.size < maxSize) {
                data.size
            } else {
                maxSize
            }
        } else {
            data.size
        }
    }


    override fun onBindViewHolder(holder: FilmPageGalleryViewHolder, position: Int) {
        val item = data[position]
        Glide
            .with(holder.binding.movieScene)
            .load(item.previewUrl)
            .into(holder.binding.movieScene)

        holder.binding.movieScene.setOnClickListener {
            onItemClick(item)
        }
    }
}

class FilmPageGalleryViewHolder(val binding: ItemSceneBinding) :
    RecyclerView.ViewHolder(binding.root)