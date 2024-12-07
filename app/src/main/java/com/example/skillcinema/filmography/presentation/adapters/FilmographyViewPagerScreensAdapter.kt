package com.example.skillcinema.filmography.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.skillcinema.Divider
import com.example.skillcinema.R
import com.example.skillcinema.data.models.PersonInfoFilmDto
import com.example.skillcinema.data.models.PersonInfoFilmDtoCollection

import com.example.skillcinema.databinding.ItemFilmographyListPageViewPagerScreenBinding

class FilmographyScreensAdapter(
    private val filmographyClickListenerInterface: FilmographyClickListenerInterface
) : ListAdapter<PersonInfoFilmDtoCollection,FilmographyPagerViewHolder>(FilmographyScreensDiffutilsCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmographyPagerViewHolder {

        return FilmographyPagerViewHolder(
            ItemFilmographyListPageViewPagerScreenBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(holder: FilmographyPagerViewHolder, position: Int) {
        val item = getItem(position)
        val adapter =
            FilmographyPersonFilmListAdapter { personInfoFilmDto -> onItemClick(personInfoFilmDto) }
        holder.binding.filmographyRecyclerView.adapter = adapter
        adapter.submitList(item.films)
        val divider = Divider(
            bottomDivider = holder.binding.root.context.resources.getDimension(R.dimen.smallest_gap)
                .toInt()
        )
        holder.binding.filmographyRecyclerView.addItemDecoration(divider)

    }

    fun onItemClick(personInfoFilmDto: PersonInfoFilmDto) {
        filmographyClickListenerInterface.onItemClick(personInfoFilmDto)
    }

    interface FilmographyClickListenerInterface {
        fun onItemClick(personInfoFilmDto: PersonInfoFilmDto)
    }
}

class FilmographyScreensDiffutilsCallback: DiffUtil.ItemCallback<PersonInfoFilmDtoCollection>(){
    override fun areItemsTheSame(
        oldItem: PersonInfoFilmDtoCollection,
        newItem: PersonInfoFilmDtoCollection
    ): Boolean =
        oldItem.title == newItem.title

    override fun areContentsTheSame(
        oldItem: PersonInfoFilmDtoCollection,
        newItem: PersonInfoFilmDtoCollection
    ): Boolean =
        oldItem == newItem

}

class FilmographyPagerViewHolder(val binding: ItemFilmographyListPageViewPagerScreenBinding) :
    RecyclerView.ViewHolder(binding.root) {

}
