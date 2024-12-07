package com.example.skillcinema.homepage.presentation

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity.MODE_PRIVATE
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.skillcinema.KEY_FIRST_LAUNCH
import com.example.skillcinema.PREFERENCES_NAME
import com.example.skillcinema.R
import com.example.skillcinema.data.models.FilmCollection
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.databinding.FragmentHomepageBinding
import com.example.skillcinema.bottomsheet.BottomSheetsAdapter
import com.example.skillcinema.Divider
import com.example.skillcinema.PageState
import com.example.skillcinema.homepage.presentation.adapters.HomepageHeaderAdapter
import com.example.skillcinema.homepage.presentation.adapters.HomepageListOfMovieCollectionAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomepageFragment: Fragment(), MenuProvider, HomepageListOfMovieCollectionAdapter.HomePageClickListenerInterface {

    private lateinit var prefs: SharedPreferences


    @Inject
    lateinit var viewModelFactory: HomepageViewModelFactory
    private val viewModel: HomepageViewModel by activityViewModels { viewModelFactory }

    private var listOfFilmCollectionAdapter = HomepageListOfMovieCollectionAdapter(this)
    private var homepageHeaderAdapter = HomepageHeaderAdapter()

    private lateinit var bottomSheetsDialog: BottomSheetDialog
    private var bottomSheetsAdapter = BottomSheetsAdapter()
    private var isDialogActive = false

    private var _binding: FragmentHomepageBinding? = null
    private val binding get() = _binding!!




    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding =
            FragmentHomepageBinding.inflate(inflater, container, false)
        return binding.root
    }


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        initListOfFilmCollectionAdapter()
        lunchOnboardingScreen()
        stateObserver()
        dataObserver()
        errorObserver()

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
                isDialogActive = false }
        }
        bottomSheetsAdapter.submitList(errorsList)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun errorObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.errorsFlow.collect {
                    if (it != null) {
                        showBottomSheetError(it)
                    }
                }
            }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun initListOfFilmCollectionAdapter() {
        val concatAdapter = ConcatAdapter(homepageHeaderAdapter, listOfFilmCollectionAdapter)
        binding.listOfFilmCollection.adapter = concatAdapter
        val dividerItemDecoration = Divider(
            bottomDivider = requireContext().resources.getDimensionPixelSize(
                R.dimen.big_vertical_gap
            )
        )
        binding.listOfFilmCollection.addItemDecoration(dividerItemDecoration)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun dataObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.filmCollectionsFlow
                    .collectLatest {
                        Log.d(
                            "dataObserver",
                            "dataObserver: ${it.size}"
                        )
                        if (it.isNotEmpty()) {
                            listOfFilmCollectionAdapter.submitList(it)
                        }
                    }

            }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun stateObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.pageState
                    .collect { state ->
                        when (state) {
                            PageState.PageLoading -> {
                                binding.loaderErrorView.visibility = View.VISIBLE
                                binding.mainScreen.visibility = View.GONE
                            }

                            PageState.PageReady -> {
                                binding.loaderErrorView.visibility = View.GONE
                                binding.mainScreen.visibility = View.VISIBLE
                            }

                            PageState.PageError -> {
                                binding.loaderErrorView.visibility = View.VISIBLE
                                binding.mainScreen.visibility = View.GONE
                                binding.loaderErrorView.stateError()
                                binding.loaderErrorView.setOnClickListener {
                                    findNavController().navigateUp()
                                }
                            }
                        }
                    }
            }
    }


    @SuppressLint("CommitPrefEdits")
    private fun lunchOnboardingScreen() {
        prefs = activity?.getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE) ?: return
        val isItFirstLaunch = prefs.getBoolean(KEY_FIRST_LAUNCH, true)

        if (isItFirstLaunch) {
            prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply()
            findNavController().navigate(R.id.action_homepageFragment_to_onboardingFragment)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


    override fun onShowAllButtonClick(filmCollection: FilmCollection) {
        val action = HomepageFragmentDirections.actionHomepageFragmentToListPageFragment(
            filmCollection = filmCollection
        )
        findNavController().navigate(action)
    }

    override fun onItemClick(filmInfoDto: FilmDto) {
        val action = HomepageFragmentDirections.actionHomepageFragmentToFilmPageFragment(
            filmInfoDto.kinopoiskId
        )
        findNavController().navigate(action)
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.bottom_navigation, menu)
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        TODO("Not yet implemented")
    }
}
