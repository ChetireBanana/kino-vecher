package com.example.skillcinema.personalpage.presentation

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.skillcinema.data.models.PersonInfoFilmDto
import com.example.skillcinema.databinding.ItemMovieCardBinding
import com.example.skillcinema.professionKeyTranslator
import com.example.skillcinema.homepage.presentation.adapters.MovieCardAdapterViewHolder

class PersonalPageFilmographyAdapter(
    private val onItemClick: (PersonInfoFilmDto) -> Unit
) : RecyclerView.Adapter<MovieCardAdapterViewHolder>() {

    private var data: MutableList<PersonInfoFilmDto> = mutableListOf()

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: List<PersonInfoFilmDto>) {
        this.data = data.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MovieCardAdapterViewHolder {

        return MovieCardAdapterViewHolder(
            ItemMovieCardBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    override fun getItemCount(): Int {
        return if (data.size >= 10){
            10
        } else {
            data.size
        }
    }


    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: MovieCardAdapterViewHolder, position: Int) {
        val item = data[position]
        holder.binding.filmTitle.text = item.nameRu ?: item.nameEn

        val profession = when (item.professionKey) {
            "ACTOR" -> item.description
            "HIMSELF" -> item.description
            "HERSELF" -> item.description
            else -> professionKeyTranslator(holder.binding.filmTitle.context,item.professionKey)
        }

        holder.binding.filmDescription.text = profession

        if (item.rating != null){
            holder.binding.filmRating.text = item.rating.toString()
        } else {
            holder.binding.filmRating.visibility = View.GONE
        }
        
        Glide
            .with(holder.binding.filmPoster)
            .load(item.posterUrlPreview)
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

        holder.binding.itemMovie.setOnClickListener {
            onItemClick(item)
        }
    }
}


class PersonalPageFilmographyViewHolder(val binding: ItemMovieCardBinding) :
    RecyclerView.ViewHolder(binding.root)