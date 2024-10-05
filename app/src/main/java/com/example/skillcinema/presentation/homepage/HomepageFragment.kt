package com.example.skillcinema.presentation.homepage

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
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity.MODE_PRIVATE
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.skillcinema.KEY_FIRST_LAUNCH
import com.example.skillcinema.PREFERENCES_NAME
import com.example.skillcinema.R
import com.example.skillcinema.data.film_model.FilmCollection
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.databinding.FragmentHomepageBinding
import com.example.skillcinema.presentation.MainViewModel
import com.example.skillcinema.presentation.MainViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomepageFragment(

) : Fragment(), MenuProvider, HomepageListOfMovieCollectionAdapter.ClickListenerInterface {

    private lateinit var prefs: SharedPreferences


    @Inject
    lateinit var viewModelFactory: MainViewModelFactory
    private val viewModel: MainViewModel by activityViewModels { viewModelFactory }

    private var listOfFilmCollectionAdapter = HomepageListOfMovieCollectionAdapter(this)
    private lateinit var bottomSheetsDialog: BottomSheetDialog
    private var bottomSheetsAdapter = BottomSheetsAdapter()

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
        val bottomSheetDialogView = layoutInflater.inflate(R.layout.bottom_sheet_dialog, null)
        bottomSheetsDialog = BottomSheetDialog(requireContext())
        bottomSheetsDialog.setContentView(bottomSheetDialogView)
        val bottomSheetRecyclerView =
            bottomSheetDialogView.findViewById<RecyclerView>(R.id.bottom_sheets_dialog_message)
        val bottomSheetDialogCloseButton =
            bottomSheetDialogView.findViewById<MaterialButton>(R.id.close_button)
        bottomSheetRecyclerView.adapter = bottomSheetsAdapter
        bottomSheetsAdapter.setData(errorsList)
        bottomSheetDialogCloseButton.setOnClickListener {
            bottomSheetsDialog.dismiss()
        }
        bottomSheetsDialog.show()

    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun errorObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.errorsFlow.collect{
                    if (it.isNotEmpty()) {
                        showBottomSheetError(it)
                    }
                }
            }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun initListOfFilmCollectionAdapter() {
        val headerAdapter = HomepageHeaderAdapter()
        val mainAdapter = listOfFilmCollectionAdapter
        val concatAdapter = ConcatAdapter(headerAdapter, mainAdapter)
        binding.listOfFilmCollection.adapter = concatAdapter
        val dividerItemDecoration = Divider(
            bottomDivider = requireContext().resources.getDimensionPixelSize(
                R.dimen.standard_vertical_big_gap
            )
        )
        binding.listOfFilmCollection.addItemDecoration(dividerItemDecoration)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun dataObserver() {
        viewLifecycleOwner.lifecycleScope
            .launch {
                viewModel.mainFilmCollectionsFlow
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
                viewModel.homePageState
                    .collect() { state ->
                        when (state) {
                            HomePageState.HomepageLoading -> {
                                binding.mainScreen.visibility =
                                    View.GONE
                                binding.loader.visibility = View.VISIBLE
                                Glide
                                    .with(binding.loaderImage)
                                    .load(R.raw.onboarding1)
                                    .into(binding.loaderImage)
                            }

                            HomePageState.HomepageReady -> {
                                binding.mainScreen.visibility =
                                    View.VISIBLE
                                binding.loader.visibility = View.GONE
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

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.bottom_navigation, menu)
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        TODO("Not yet implemented")
    }

    override fun onShowAllButtonClick(filmCollection: FilmCollection) {
        val action = HomepageFragmentDirections.actionHomepageFragmentToListPageFragment(
            filmCollection
        )
        findNavController().navigate(action)
    }

    override fun onItemClick(filmDto: FilmDto) {
        Toast.makeText(requireContext(), filmDto.nameRu, Toast.LENGTH_SHORT).show()
    }
}
