package com.example.skillcinema.filmpage.presentation

import android.annotation.SuppressLint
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
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.skillcinema.Divider
import com.example.skillcinema.PageState
import com.example.skillcinema.R
import com.example.skillcinema.bottomsheet.BottomSheetsAdapter
import com.example.skillcinema.data.models.FilmCollection
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.data.models.StaffDto
import com.example.skillcinema.data.models.StaffList
import com.example.skillcinema.databinding.FragmentFilmpageBinding
import com.example.skillcinema.filmpage.presentation.adapters.FilmCrewListAdapter
import com.example.skillcinema.filmpage.presentation.adapters.FilmPageGalleryAdapter
import com.example.skillcinema.gallerylistpage.data.ImagesCollection
import com.example.skillcinema.homepage.presentation.adapters.MovieCollectionAdapter
import com.example.skillcinema.seasonspage.data.SeasonsList
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FilmPageFragment : Fragment(), MenuProvider {

    private var _binding: FragmentFilmpageBinding? = null
    private val binding get() = _binding!!

    private val args: FilmPageFragmentArgs by navArgs()

    @Inject
    lateinit var viewModelFactory: FilmPageViewModelFactory
    private val viewModel: FilmPageViewModel by viewModels { viewModelFactory }

    private var seasonsList: SeasonsList? = null
    private var actors: StaffList? = null
    private var staff: StaffList? = null
    private var images: ImagesCollection? = null
    private var similars: FilmCollection? = null

    private lateinit var bottomSheetsDialog: BottomSheetDialog
    private var bottomSheetsAdapter = BottomSheetsAdapter()
    private var isDialogActive = false

    private var actorsListAdapter = FilmCrewListAdapter { crewItem -> onStaffItemClicked(crewItem) }
    private var crewListAdapter = FilmCrewListAdapter { crewItem -> onStaffItemClicked(crewItem) }
    private var filmPageGalleryAdapter =
        FilmPageGalleryAdapter { position -> onGalleryItemClicked(position) }
    private var similarMoviesCollectionAdapter =
        MovieCollectionAdapter { movieItem -> onSimilarMovieItemClicked(movieItem) }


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

        loadFilmInfo(args.kinopoiskId)
        initFilmPage()
        stateObserver()
        clickListeners()

    }

    private fun clickListeners() {
        binding.longDescription.setOnClickListener {
            binding.longDescription.toggle()
        }
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.showAllSeasonsButton.setOnClickListener {
            val action =
                FilmPageFragmentDirections.actionFilmPageFragmentToSeasonsPageFragment(args.kinopoiskId)
            findNavController().navigate(action)
        }
        binding.showAllActorsButton.setOnClickListener {
            actors?.let {
                val action =
                    FilmPageFragmentDirections.actionFilmPageFragmentToStaffListPageFragment(it)
                findNavController().navigate(action)
            }
        }
        binding.showAllCreatorsButton.setOnClickListener {
            staff?.let {
                val action =
                    FilmPageFragmentDirections.actionFilmPageFragmentToStaffListPageFragment(it)
                findNavController().navigate(action)
            }
        }
        binding.showAllGalleryButton.setOnClickListener {
            val action =
                FilmPageFragmentDirections.actionFilmPageFragmentToGalleryFragment(args.kinopoiskId)
            findNavController().navigate(action)
        }

        binding.showAllSimilarMoviesButton.setOnClickListener {
            similars?.let {
                val action =
                    FilmPageFragmentDirections
                        .actionFilmPageFragmentToFilmCollectionListPageFragment(it)
                findNavController().navigate(action)
            }
        }

    }

    private fun loadFilmInfo(kinopoiskId: Int) {
        Log.d("loadFilmInfo", kinopoiskId.toString())
        lifecycleScope.launch {
            viewModel.loadFilmInfo(kinopoiskId)
        }
    }

    private fun initFilmPage() {
        filmMainDescriptionObserver()
        seasonsAndSeriesObserver()
        actorsObserver()
        staffObserver()
        galleryObserver()
        similarMoviesObserver()
        errorsObserver()
    }


    private fun filmMainDescriptionObserver() {
        Log.d("filmInfoObserver", "init filmInfoObserver")
        lifecycleScope.launch {
            viewModel.mainDescriptionFlow.collect { filmCollected ->
                if (filmCollected != null) {
                    Log.d("filmInfoObserver", "film collected ${filmCollected.ratingAgeLimits}")
                    initMainDescriptionBlock(filmCollected)
                }
            }

        }
    }

    private fun seasonsAndSeriesObserver() {
        lifecycleScope.launch {
            viewModel.seasonsInfoFlow.collect { seasonsInfo ->
                if (seasonsInfo != null) {
                    Log.d("seasonsAndSeriesObserver", " ${seasonsInfo.total}")
                    seasonsList = seasonsInfo
                    initSeasonsBlock(seasonsInfo)
                }
            }
        }
    }

    private fun actorsObserver() {
        lifecycleScope.launch {
            viewModel.actorsFlow.collect { actorsInfo ->
                if (actorsInfo != null) {
                    actors = actorsInfo
                    initActorsBlock(actorsInfo)
                }
            }
        }
    }

    private fun staffObserver() {
        lifecycleScope.launch {
            viewModel.staffFlow.collect { staffInfo ->
                if (staffInfo != null) {
                    staff = staffInfo
                    initCreatorsBlock(staffInfo)
                }
            }
        }
    }

    private fun galleryObserver() {
        lifecycleScope.launch {
            viewModel.imagesFlow.collect { imagesCollected ->
                if (imagesCollected != null) {
                    images = imagesCollected
                    initGalleryBlock(imagesCollected)
                }
            }
        }
    }

    private fun errorsObserver() {
        lifecycleScope.launch {
            viewModel.errorsFlow.collect { errorList ->
                if (errorList.isNotEmpty()) {
                    showBottomSheetError(errorList)
                }
            }

        }
    }


    private fun similarMoviesObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.similarFilmsFlow.collect { similarFilms ->
                    if (similarFilms != null) {
                        similars = similarFilms
                        initSimilarMoviesBlock(similarFilms)
                    }
                }
            }
    }


    private fun stateObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.filmPgeState.collect { state ->
                    when (state) {
                        PageState.PageLoading -> {
                            binding.loaderErrorView.visibility = View.VISIBLE
                            binding.mainScreen.visibility = View.GONE
                        }

                        PageState.PageReady -> {
                            binding.loaderErrorView.visibility = View.GONE
                            binding.mainScreen.visibility = View.VISIBLE
                        }

                        is PageState.PageError -> {
                            binding.loaderErrorView.visibility = View.VISIBLE
                            binding.mainScreen.visibility = View.GONE
                            binding.loaderErrorView.stateError()
                        }
                    }
                }
            }
    }


    private fun initMainDescriptionBlock(filmWithInfo: FilmDto) {
        Glide
            .with(requireContext())
            .load(filmWithInfo.posterUrl)
            .into(binding.filmPoster)
        if (filmWithInfo.logoUrl != null) {
            binding.filmLogo.visibility = View.VISIBLE
            binding.filmTitle.visibility = View.GONE
            Glide
                .with(requireContext())
                .load(filmWithInfo.logoUrl)
                .into(binding.filmLogo)
        } else {
            binding.filmLogo.visibility = View.GONE
            binding.filmTitle.visibility = View.VISIBLE
            binding.filmTitle.text = filmWithInfo.nameRu ?: filmWithInfo.nameOriginal
        }

        val rating = if (filmWithInfo.ratingKinopoisk != null) {
            filmWithInfo.ratingKinopoisk.toString()
        } else {
            if (filmWithInfo.ratingImdb != null) {
                filmWithInfo.ratingImdb.toString()
            } else {
                null
            }
        }

        val ratingOtherName: List<String?> =
            listOfNotNull(rating, filmWithInfo.nameOriginal)
        binding.ratingOtherName.text = ratingOtherName.joinToString(", ")

        val genre = if (filmWithInfo.genres.isNotEmpty()) {
            filmWithInfo.genres[0].genre
        } else {
            null
        }

        val yearGenresSeasons: List<String?> = listOfNotNull(
            filmWithInfo.year.toString(),
            genre
        )
        binding.yearGenresSeasons.text = yearGenresSeasons.joinToString(", ")

        val length = filmWithInfo.filmLength
        val duration = if (length != null) {
            val lengthHours = length / 60
            val lengthMinutes = length % 60
            "${lengthHours}ч ${lengthMinutes}мин"
        } else {
            null
        }

        val ratingAgeLimits = filmWithInfo.ratingAgeLimits
        val ratingAge = if (ratingAgeLimits != null) {
            "${ratingAgeLimits.filter { it.isDigit() }}+"
        } else {
            null
        }

        val country = if (filmWithInfo.countries.isNotEmpty()) {
            filmWithInfo.countries[0].country
        } else {
            null
        }

        val countryLengthAge: List<String?> =
            listOfNotNull(country, duration, ratingAge)
        binding.countryLengthAge.text = countryLengthAge.joinToString(", ")

        if (filmWithInfo.shortDescription != null) {
            binding.shortDescription.text = filmWithInfo.shortDescription
        } else {
            binding.shortDescription.visibility = View.GONE
        }

        if (filmWithInfo.description != null) {
            binding.longDescription.text = filmWithInfo.description
        } else {
            binding.longDescription.visibility = View.GONE
        }
    }

    private fun initSeasonsBlock(seasonsListInfo: SeasonsList) {
        val seasonsQuantity = resources.getQuantityString(
            R.plurals.seasons_description,
            seasonsListInfo.total,
            seasonsListInfo.total
        )
        val episodesQuantity = resources.getQuantityString(
            R.plurals.episodes_description,
            seasonsListInfo.total,
            seasonsListInfo.total
        )
        val seasonsDescription = if (seasonsListInfo.total == 0) {
            listOf(seasonsQuantity, episodesQuantity).joinToString(" ")
        } else {
            episodesQuantity
        }
        binding.seasonsAndSeriesDescription.text = seasonsDescription
        binding.yearGenresSeasons.text =
            listOf(binding.yearGenresSeasons.text, seasonsQuantity).joinToString(", ")
        binding.seasonsAndSeriesList.visibility = View.VISIBLE
    }

    @SuppressLint("SetTextI18n")
    private fun initActorsBlock(actorsList: StaffList) {
        binding.allActorsRecycler.adapter = actorsListAdapter
        val maxSize = 20
        actorsListAdapter.setDate(actorsList.items)
        actorsListAdapter.setMaxSize(maxSize)
        val dividerItemDecoration = Divider(
            bottomSpacing = resources.getDimensionPixelSize(R.dimen.smallest_gap),
            rightSpacing = resources.getDimensionPixelSize(R.dimen.smallest_gap),
            rightFooter = resources.getDimensionPixelSize(R.dimen.start_end_margin),
        )
        binding.allActorsRecycler.addItemDecoration(dividerItemDecoration)
        if (actorsList.items.size > maxSize) {
            binding.showAllActorsButton.visibility = View.VISIBLE
            binding.showAllActorsButton.text = actorsList.items.size.toString()
        }

        binding.actorsList.visibility = View.VISIBLE

    }

    private fun initCreatorsBlock(creatorsList: StaffList) {
        binding.creatorsRecycler.adapter = crewListAdapter
        val maxSize = 6
        crewListAdapter.setDate(creatorsList.items)
        crewListAdapter.setMaxSize(maxSize)
        val dividerItemDecoration = Divider(
            bottomSpacing = resources.getDimensionPixelSize(R.dimen.smallest_gap),
            rightSpacing = resources.getDimensionPixelSize(R.dimen.smallest_gap),
            rightFooter = resources.getDimensionPixelSize(R.dimen.start_end_margin)
        )
        binding.creatorsRecycler.addItemDecoration(dividerItemDecoration)
        if (creatorsList.items.size > maxSize) {
            binding.showAllCreatorsButton.visibility = View.VISIBLE
            binding.showAllCreatorsButton.text = creatorsList.items.size.toString()
        }
        binding.creatorsList.visibility = View.VISIBLE
    }

    private fun initGalleryBlock(imagesCollected: ImagesCollection) {
        binding.galleryRecycler.adapter = filmPageGalleryAdapter

        if (imagesCollected.items.size > 20) {
            binding.showAllGalleryButton.visibility = View.VISIBLE
            binding.showAllGalleryButton.text = imagesCollected.items.size.toString()
        }
        val itemDecoration = Divider(
            rightSpacing = resources.getDimensionPixelSize(R.dimen.smallest_gap)
        )
        binding.galleryRecycler.addItemDecoration(itemDecoration)
        filmPageGalleryAdapter.setData(imagesCollected.items)
        binding.gallery.visibility = View.VISIBLE
    }

    private fun initSimilarMoviesBlock(similarFilms: FilmCollection) {
        binding.similarMoviesRecycler.adapter = similarMoviesCollectionAdapter
        Log.d("similarFilms", "initSimilarMoviesBlock ${similarFilms.items.size} ")
        similarMoviesCollectionAdapter.setData(similarFilms.items)
        if (similarFilms.items.size > 20) {
            binding.showAllSimilarMoviesButton.visibility = View.VISIBLE
            binding.showAllSimilarMoviesButton.text = similarFilms.items.size.toString()
        }
        val itemDecoration = Divider(
            rightSpacing = resources.getDimensionPixelSize(R.dimen.smallest_gap)
        )
        binding.similarMoviesRecycler.addItemDecoration(itemDecoration)
        binding.similarMovies.visibility = View.VISIBLE
    }

    @SuppressLint("InflateParams")
    private fun showBottomSheetError(errorsList: List<String>) {
        if (!isDialogActive) {
            isDialogActive = true
            val bottomSheetDialogView = layoutInflater.inflate(R.layout.bottom_sheet_dialog, null)
            bottomSheetsDialog = BottomSheetDialog(requireContext())
            bottomSheetsDialog.setContentView(bottomSheetDialogView)
            val bottomSheetRecyclerView =
                bottomSheetDialogView.findViewById<RecyclerView>(R.id.bottom_sheets_dialog_message)
            val bottomSheetDialogCloseButton =
                bottomSheetDialogView.findViewById<MaterialButton>(R.id.close_button)
            bottomSheetRecyclerView.adapter = bottomSheetsAdapter
            bottomSheetDialogCloseButton.setOnClickListener {
                bottomSheetsDialog.dismiss()
            }
            bottomSheetsDialog.show()
            bottomSheetsDialog.dismissWithAnimation = true
            bottomSheetsDialog.setOnCancelListener {
                isDialogActive = false
            }
        }
        bottomSheetsAdapter.submitList(errorsList)
    }


    private fun onSimilarMovieItemClicked(movieItem: FilmDto) {
        val action = FilmPageFragmentDirections.actionFilmPageFragmentSelf(
            movieItem.kinopoiskId
        )
        findNavController().navigate(action)
    }

    private fun onStaffItemClicked(crewItem: StaffDto) {
        val action =
            FilmPageFragmentDirections.actionFilmPageFragmentToPersonalPageFragment(crewItem.staffId)
        findNavController().navigate(action)
    }

    private fun onGalleryItemClicked(position: Int) {
         if (images != null) {
             val action = FilmPageFragmentDirections.actionFilmPageFragmentToFullScreenGalleryDialogFragment(
                 images!!,position
             )
             findNavController().navigate(action)
         }
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.bottom_navigation, menu)
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        TODO("Not yet implemented")
    }
}