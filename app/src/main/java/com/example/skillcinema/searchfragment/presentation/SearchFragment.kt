package com.example.skillcinema.searchfragment.presentation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import com.example.skillcinema.Divider
import com.example.skillcinema.R
import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.databinding.FragmentSearchBinding
import com.example.skillcinema.searchfragment.presentation.adapters.SearchResultPagingAdapter
import com.example.skillcinema.showBottomSheetError
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SearchFragment: Fragment() {


    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var searchFragmentViewModelFactory: SearchFragmentViewModelFactory
    private val searchFragmentViewModel: SearchFragmentViewModel by activityViewModels { searchFragmentViewModelFactory }

    private val searchResultAdapter = SearchResultPagingAdapter { item -> onItemClicked(item) }



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("SearchFragment", "onCreateView")
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("SearchFragment", "onViewCreated")

        listeners()
        initView()
        initSearchPreferencesIndicator()
        initAdapter()
        searchResultObserver()
    }

    private fun searchResultObserver() {
        lifecycleScope.launch {
            searchResultAdapter.loadStateFlow.collectLatest { loadState ->
                when (loadState.refresh) {
                    is LoadState.Loading -> {
                        Log.d("SearchFragment searchResultObserver", "Loading")
                        binding.viewStartPlaceholder.visibility = View.GONE
                        binding.loadingPlaceholder.visibility = View.VISIBLE
                        binding.searchFailedPlaceholder.visibility = View.GONE
                    }

                    is LoadState.NotLoading -> {
                        Log.d("SearchFragment searchResultObserver", "NotLoading")
                        if (searchFragmentViewModel.isSearchPreferencesSettingsDefault()
                            && searchFragmentViewModel.keyword.isNullOrEmpty()
                        ) {
                            binding.viewStartPlaceholder.visibility = View.VISIBLE
                            binding.loadingPlaceholder.visibility = View.GONE
                            binding.searchFailedPlaceholder.visibility = View.GONE
                        }

                        if (searchResultAdapter.itemCount == 0) {
                            binding.viewStartPlaceholder.visibility = View.GONE
                            binding.loadingPlaceholder.visibility = View.GONE
                            binding.searchFailedPlaceholder.visibility = View.VISIBLE
                        } else {
                            binding.viewStartPlaceholder.visibility = View.GONE
                            binding.loadingPlaceholder.visibility = View.GONE
                            binding.searchFailedPlaceholder.visibility = View.GONE
                        }
                    }

                    is LoadState.Error -> {
                        Log.d("SearchFragment searchResultObserver", "Error")
                        binding.viewStartPlaceholder.visibility = View.GONE
                        binding.loaderErrorView.stateError()
                        showBottomSheetError(
                            listOf(
                                requireContext().getString(
                                    R.string.movie_api_error,
                                    getString(
                                        R.string.search_fragment_searchresults_error
                                    )
                                )
                            )
                        )
                    }
                }
            }
        }
    }

    private fun observePagedMovieCollection() {

        Log.d("SearchFragment", "observePagedMovieCollection init")

        searchFragmentViewModel.getSearchResultsPagedCollection().onEach {
            Log.d("SearchFragment", "observePagedMovieCollection onEach")
            searchResultAdapter.submitData(it)
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }


    private fun initAdapter() {
        Log.d("SearchFragment", "initAdapter")
        binding.recyclerView.adapter = searchResultAdapter

        val divider = Divider(
            bottomSpacing = 8
        )

        binding.recyclerView.addItemDecoration(divider)
    }

    private fun initSearchPreferencesIndicator() {
        val colorActive = requireContext().getColor(R.color.dark_grey)
        val colorInactive = requireContext().getColor(R.color.grey)
        if (searchFragmentViewModel.isSearchPreferencesSettingsDefault()) {
            binding.searchPreferencesButton.setColorFilter(colorInactive)
        } else {
            binding.searchPreferencesButton.setColorFilter(colorActive)
        }
    }

    private fun initView() {
        Log.d("SearchFragment", "initView init")
        if (searchFragmentViewModel.isSearchPreferencesSettingsDefault()
            && searchFragmentViewModel.keyword.isNullOrEmpty()
        ) {
            Log.d("SearchFragment", "initView if")
            binding.viewStartPlaceholder.visibility = View.VISIBLE

        } else {
            Log.d("SearchFragment", "initView else")
            binding.viewStartPlaceholder.visibility = View.GONE

            searchFragmentViewModel.keyword?.let {
                binding.searchBarEditText.setText(it)
            }
            observePagedMovieCollection()


        }
    }


    private fun listeners() {
        val handler = Handler(Looper.getMainLooper())

        binding.searchPreferencesButton.setOnClickListener {
            val action = SearchFragmentDirections.actionSearchFragmentToSearchPreferencesFragment()
            findNavController().navigate(action)
        }

        binding.searchBarEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                Log.d("afterTextChanged", "afterTextChanged")
                val searchQuery = s.toString()

                if (searchQuery.isEmpty()) {
                    Log.d("afterTextChanged", "searchQuery.isEmpty()")
                    if (!searchFragmentViewModel.isSearchPreferencesSettingsDefault()) {
                        Log.d("afterTextChanged", "not Default")
                        handler.removeCallbacksAndMessages(null)
                        handler.postDelayed({
                            searchFragmentViewModel.keyword = searchQuery
                            observePagedMovieCollection()
                        }, 3000)
                    } else {
                        handler.removeCallbacksAndMessages(null)
                        Log.d("afterTextChanged", "Default")
                    }
                } else {
                    Log.d("afterTextChanged", "searchQuery not empty")
                    if (searchFragmentViewModel.keyword != searchQuery) {
                        Log.d("afterTextChanged", "keyword != searchQuery")
                        handler.removeCallbacksAndMessages(null)
                        handler.postDelayed({
                            searchFragmentViewModel.keyword = searchQuery
                            observePagedMovieCollection()
                        }, 3000)
                    } else {
                        handler.removeCallbacksAndMessages(null)
                        Log.d("afterTextChanged", "keyword == searchQuery")
                    }
                }
            }
        })
    }

    private fun onItemClicked(item: FilmDto) {
        val action =
            SearchFragmentDirections.actionSearchFragmentToFilmPageFragment(item.kinopoiskId)
        findNavController().navigate(action)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}