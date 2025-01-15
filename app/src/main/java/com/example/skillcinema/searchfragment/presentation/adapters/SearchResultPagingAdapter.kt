package com.example.skillcinema.searchfragment.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.databinding.ItemFilmographyFilmCardBinding

class SearchResultPagingAdapter(
    private val onItemClick: (FilmDto) -> Unit
) : PagingDataAdapter<FilmDto, SearchResultPagingAdapterViewHolder>(
    SearchResultPagingAdapterDiffUtilCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SearchResultPagingAdapterViewHolder {
        return SearchResultPagingAdapterViewHolder(
            ItemFilmographyFilmCardBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: SearchResultPagingAdapterViewHolder, position: Int) {
        val item = getItem(position)
        if (item != null) {
            holder.binding.nameTextView.text = item.nameRu ?: item.nameOriginal

            val filmDescription =
                mutableListOf(item.year, item.genres[0].genre).filterNotNull().joinToString(", ")

            holder.binding.descriptionTextView.text = filmDescription

            if (item.ratingKinopoisk == null) {
                if (item.ratingImdb != null) {
                    holder.binding.filmRating.text = item.ratingImdb.toString()
                } else {
                    holder.binding.filmRating.visibility = View.INVISIBLE
                }
            } else {
                holder.binding.filmRating.text = item.ratingKinopoisk.toString()
            }
            Glide
                .with(holder.binding.filmPoster)
                .load(item.posterUrlPreview)
                .into(holder.binding.filmPoster)
//            when (item.haveSeenMarker) {
//                false -> {
//                    holder.binding.haveSeenMarker.visibility = View.INVISIBLE
//                    holder.binding.filmPoster.foreground = null
//                }
//
//                true -> {
//                    holder.binding.haveSeenMarker.visibility = View.VISIBLE
//                    holder.binding.filmPoster.foreground =
//                        holder.binding.filmPoster.context.getDrawable(R.drawable.seen_gradient_filler)
//                }
//            }
            holder.binding.itemLayout.setOnClickListener{
                onItemClick(item)
            }
        }
    }

}


class SearchResultPagingAdapterDiffUtilCallback : DiffUtil.ItemCallback<FilmDto>() {
    override fun areItemsTheSame(oldItem: FilmDto, newItem: FilmDto): Boolean =
        oldItem.kinopoiskId == newItem.kinopoiskId

    override fun areContentsTheSame(oldItem: FilmDto, newItem: FilmDto): Boolean =
        oldItem == newItem


}

class SearchResultPagingAdapterViewHolder(val binding: ItemFilmographyFilmCardBinding) :
    RecyclerView.ViewHolder(binding.root)