package com.example.skillcinema.presentation.filmlistpage

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.skillcinema.PREMIERS_TAG
import com.example.skillcinema.R
import com.example.skillcinema.data.film_model.FilmCollection
import com.example.skillcinema.data.film_model.FilmDto
import com.example.skillcinema.databinding.FragmentFilmCollectionListpageBinding
import com.example.skillcinema.presentation.homepage.HomepageViewModel
import com.example.skillcinema.presentation.homepage.HomepageViewModelFactory
import com.example.skillcinema.presentation.adapters.Divider
import com.example.skillcinema.presentation.adapters.MovieCollectionAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class FilmCollectionListPageFragment() : Fragment(), MenuProvider {

    private var _binding: FragmentFilmCollectionListpageBinding? = null
    private val binding get() = _binding!!

    private val args: FilmCollectionListPageFragmentArgs by navArgs()


    @Inject
    lateinit var viewModelFactory: HomepageViewModelFactory
    private val viewModel: HomepageViewModel by activityViewModels {viewModelFactory}

    private val listPagePagingAdapter = ListPagePagingAdapter{item -> onItemClick(item)}
    private val movieCollectionAdapter = MovieCollectionAdapter{item -> onItemClick(item)}

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilmCollectionListpageBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.title.text = args.collection.title
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        initAdapterAndSetData()
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun initAdapterAndSetData() {
         when (args.collection.tag) {
            PREMIERS_TAG -> {
                binding.recyclerView.adapter = movieCollectionAdapter
                movieCollectionAdapter.setData(args.collection.items)
            }
            else -> {
                binding.recyclerView.adapter = listPagePagingAdapter
                filmCollectionObserver(args.collection)
            }
        }
        val dividerItemDecoration = Divider(
            rightDivider = requireContext().resources.getDimensionPixelSize(
                R.dimen.list_page_horizontal_vertical_gap
            ),
            bottomDivider = requireContext().resources.getDimensionPixelSize(
                R.dimen.list_page_horizontal_vertical_gap
            ),
            footer = 0
        )
        binding.recyclerView.addItemDecoration(dividerItemDecoration)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun filmCollectionObserver(collection: FilmCollection) {
            viewModel.getPagedCollection(collection).onEach {
                listPagePagingAdapter.submitData(it)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }


    private fun onItemClick (filmInfoDto: FilmDto) {
            Toast.makeText(requireContext(), filmInfoDto.nameRu, Toast.LENGTH_SHORT).show()
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.bottom_navigation, menu)
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        TODO("Not yet implemented")
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }
}