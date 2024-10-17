package com.example.skillcinema.presentation.filmpage

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.data.film_model.Images
import com.example.skillcinema.data.film_model.StaffDto
import com.example.skillcinema.databinding.FragmentFilmpageBinding
import com.example.skillcinema.presentation.adapters.filmpageadapters.FilmCrewListAdapter
import com.example.skillcinema.presentation.adapters.filmpageadapters.FilmPageGalleryAdapter
import com.example.skillcinema.presentation.adapters.MovieCollectionAdapter
import dagger.hilt.android.AndroidEntryPoint
import io.github.glailton.expandabletextview.EXPAND_TYPE_LAYOUT
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FilmPageFragment(

): Fragment(), MenuProvider {

    private var _binding: FragmentFilmpageBinding? = null
    private val binding get() = _binding!!

    private val args: FilmPageFragmentArgs by navArgs()

    @Inject
    lateinit var viewModelFactory: FilmPageViewModelFactory
    private val viewModel: FilmPageViewModel by viewModels { viewModelFactory }


    private var movieCollectionAdapter =
        MovieCollectionAdapter { movieItem -> onMovieItemClicked(movieItem) }
    private var crewListAdapter = FilmCrewListAdapter { crewItem -> onCrewItemClicked(crewItem) }
    private var filmPageGalleryAdapter =
        FilmPageGalleryAdapter { sceneItem -> onSceneItemClicked(sceneItem) }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilmpageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadFilmInfo(args.filmdto)
        initFilmPage()
        stateObserver()
        clickListeners()

    }

    private fun clickListeners() {
        binding.longDescription.setOnClickListener {
            binding.longDescription.toggle()
        }
    }

    private fun initFilmPage() {
        filmMainDescriptionObserver()
    }

    private fun loadFilmInfo(filmDto: FilmDto) {
        Log.d("loadFilmInfo", "${filmDto.nameRu}")
        lifecycleScope.launch {
            viewModel.loadFilmInfo(filmDto)
        }
    }

    private fun filmMainDescriptionObserver() {
        Log.d("filmInfoObserver", "init filmInfoObserver")
        lifecycleScope.launch {
            viewModel.mainDescriptionFlow.collect { filmCollected ->
                if (filmCollected != null) {
                    Log.d("filmInfoObserver", "film collected ${filmCollected.ratingAgeLimits}")
                    initMainDescription(filmCollected)
                }
            }

        }
    }

    private fun stateObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.filmPgeState.collect { state ->
                    when (state) {
                        FilmPageState.FilmPageLoading -> {
                            binding.loader.visibility = View.VISIBLE
                            binding.mainScreen.visibility = View.GONE
                        }

                        FilmPageState.FilmPageReady -> {
                            binding.loader.visibility = View.GONE
                            binding.mainScreen.visibility = View.VISIBLE
                        }
                    }
                }

            }
    }


    private fun initMainDescription(filmWithInfo: FilmDto) {
        Glide
            .with(requireContext())
            .load(filmWithInfo!!.posterUrl)
            .into(binding.filmPoster)
        if (filmWithInfo!!.logoUrl != null) {
            binding.filmLogo.visibility = View.VISIBLE
            binding.filmTitle.visibility = View.GONE
            Glide
                .with(requireContext())
                .load(filmWithInfo!!.logoUrl)
                .into(binding.filmLogo)
        } else {
            binding.filmLogo.visibility = View.GONE
            binding.filmTitle.visibility = View.VISIBLE
            binding.filmTitle.text = filmWithInfo!!.nameRu ?: filmWithInfo!!.nameOriginal
        }

        val rating = if (filmWithInfo!!.ratingKinopoisk != null) {
            filmWithInfo!!.ratingKinopoisk.toString()
        } else {
            if (filmWithInfo!!.ratingImdb != null) {
                filmWithInfo!!.ratingImdb.toString()
            } else {
                null
            }
        }

        val ratingOtherName: List<String?> =
            listOfNotNull(rating, filmWithInfo!!.nameOriginal)
        binding.ratingOtherName.text = ratingOtherName.joinToString(", ")

        val yearGenresSeasons:List<String?> = listOfNotNull(filmWithInfo!!.year.toString(), filmWithInfo!!.genres[0].genre, filmWithInfo!!.seasons.size.toString())
        binding.yearGenresSeasons.text = yearGenresSeasons.joinToString(", ")

        val length = filmWithInfo!!.filmLength
        val duration = if (length != null) {
            val lengthHours = length / 60
            val lengthMinutes = length % 60
            "${lengthHours}ч ${lengthMinutes}мин"
        } else {
            null
        }

        val ratingAgeLimits = filmWithInfo!!.ratingAgeLimits
        val ratingAge = if (ratingAgeLimits != null) {
            "${ratingAgeLimits.filter { it.isDigit() }}+"
        } else {
            null
        }

        val countryLengthAge: List<String?> = listOfNotNull(filmWithInfo!!.countries[0].country, duration, ratingAge)
        binding.countryLengthAge.text = countryLengthAge.joinToString(", ")

        if (filmWithInfo.shortDescription != null) {
            binding.shortDescription.text = filmWithInfo.shortDescription
        } else {
            binding.shortDescription.visibility = View.GONE
        }

        if (filmWithInfo.description != null) {
            binding.longDescription.text = filmWithInfo.description
        }else {
            binding.longDescription.visibility = View.GONE
        }
    }


    private fun onMovieItemClicked(movieItem: FilmDto) {
        TODO("Not yet implemented")
    }

    private fun onCrewItemClicked(crewItem: StaffDto) {
        TODO("Not yet implemented")
    }

    private fun onSceneItemClicked(sceneItem: Images) {
        TODO("Not yet implemented")
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        TODO("Not yet implemented")
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        TODO("Not yet implemented")
    }
}