package com.example.skillcinema.filmography.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.skillcinema.R
import com.example.skillcinema.data.models.PersonInfoFilmDto
import com.example.skillcinema.databinding.ItemFilmographyFilmCardBinding
import com.example.skillcinema.professionKeyTranslator

class FilmographyPersonFilmListAdapter(
    private val onItemClick: (PersonInfoFilmDto) -> Unit
) : ListAdapter<PersonInfoFilmDto, PersonalPageFilmographyViewHolder>(FilmographyDiffutilsCallback()) {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PersonalPageFilmographyViewHolder {

        return PersonalPageFilmographyViewHolder(
            ItemFilmographyFilmCardBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: PersonalPageFilmographyViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.nameTextView.text = item.nameRu ?: item.nameEn

        if (item.genre == null && item.year == null) {
            val profession = when (item.professionKey) {
                "ACTOR" -> item.description
                "HIMSELF" -> item.description
                "HERSELF" -> item.description
                else -> professionKeyTranslator(holder.binding.nameTextView.context, item.professionKey)
            }

            holder.binding.descriptionTextView.text = profession
        } else {
            val year = item.year
            val genre = item.genre
            holder.binding.descriptionTextView.text = listOfNotNull(year, genre)
                .joinToString(", ")
        }

        if (item.rating != null) {
            holder.binding.filmRating.text = item.rating.toString()
        } else {
            holder.binding.filmRating.visibility = View.GONE
        }

        val image = if (item.posterUrlPreview != null) {
            item.posterUrlPreview
        } else {
            R.raw.noposter
        }

        Glide
            .with(holder.binding.filmPoster)
            .load(image)
            .into(holder.binding.filmPoster)
//        when (item.haveSeenMarker) {
//            false -> {
//                holder.binding.haveSeenMarker.visibility = View.INVISIBLE
//                holder.binding.filmPoster.foreground = null
//            }
//
//            true -> {
//                holder.binding.haveSeenMarker.visibility = View.VISIBLE
//                holder.binding.filmPoster.foreground =
//                    holder.binding.filmPoster.context.getDrawable(R.drawable.seen_gradient_filler)
//            }
//        }

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }
    }
}

class FilmographyDiffutilsCallback : DiffUtil.ItemCallback<PersonInfoFilmDto>() {
    override fun areItemsTheSame(oldItem: PersonInfoFilmDto, newItem: PersonInfoFilmDto): Boolean =
        oldItem.filmId == newItem.filmId


    override fun areContentsTheSame(
        oldItem: PersonInfoFilmDto,
        newItem: PersonInfoFilmDto
    ): Boolean = oldItem == newItem
}


class PersonalPageFilmographyViewHolder(val binding: ItemFilmographyFilmCardBinding) :
    RecyclerView.ViewHolder(binding.root)