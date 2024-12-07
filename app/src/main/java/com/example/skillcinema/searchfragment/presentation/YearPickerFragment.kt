package com.example.skillcinema.searchfragment.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.skillcinema.Divider
import com.example.skillcinema.databinding.FragmentSearchPreferencesYearPickerBinding
import com.example.skillcinema.searchfragment.presentation.adapters.YearPickerAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class YearPickerFragment : Fragment() {

    private var _binding: FragmentSearchPreferencesYearPickerBinding? = null
    val binding get() = _binding!!


    @Inject
    lateinit var searchFragmentViewModelFactory: SearchFragmentViewModelFactory
    private val viewModel: SearchFragmentViewModel by viewModels { searchFragmentViewModelFactory }

    private val yearFromAdapter = YearPickerAdapter { yearClicked -> onYearFromClick(yearClicked) }
    private val yearToAdapter = YearPickerAdapter { yearClicked -> onYearToClick(yearClicked) }

    private val yearRange = (1895..3000).toList()


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchPreferencesYearPickerBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAdapters()
        clickListeners()
        initYearIndicators()

        binding.yearToRecycler.addOnScrollListener(object: RecyclerView.OnScrollListener(){
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    initYearIndicators()
                }
            }
        })
    }

    private fun initYearIndicators() {
        val gridLayoutManagerFrom = binding.yearFromRecycler.layoutManager as GridLayoutManager
        val firstVisibleYearFrom = gridLayoutManagerFrom.findFirstCompletelyVisibleItemPosition()
        val lastVisibleYearFrom = gridLayoutManagerFrom.findLastCompletelyVisibleItemPosition()

        binding.yearFromIndicator.text =
            listOf(yearRange[firstVisibleYearFrom], yearRange[lastVisibleYearFrom]).joinToString(" - ")

        val gridLayoutManagerTo = binding.yearToRecycler.layoutManager as GridLayoutManager
        val firstVisibleYearTo = gridLayoutManagerTo.findFirstCompletelyVisibleItemPosition()
        val lastVisibleYearTo = gridLayoutManagerTo.findLastCompletelyVisibleItemPosition()

        binding.yearToIndicator.text =
            listOf(yearRange[firstVisibleYearTo], yearRange[lastVisibleYearTo]).joinToString(" - ")

    }

    private fun clickListeners() {
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        }


    private fun initAdapters() {
        binding.yearFromRecycler.adapter = yearFromAdapter
        binding.yearToRecycler.adapter = yearToAdapter

        yearFromAdapter.setData(yearRange)
        yearToAdapter.setData(yearRange)

        val columnsCount = binding.yearToRecycler.measuredWidth % 80
        val rightDivider =
            (binding.yearToRecycler.measuredWidth - 80 * columnsCount) / (columnsCount - 1)

        val divider = Divider(
            rightDivider = rightDivider,
            bottomDivider = 8
        )
        binding.yearToRecycler.addItemDecoration(divider)
        binding.yearFromRecycler.addItemDecoration(divider)

        if (viewModel.yearFrom != null) {
            yearFromAdapter.choseYear(viewModel.yearFrom, yearRange.indexOf(viewModel.yearFrom))
            binding.yearToRecycler.scrollToPosition(yearRange.indexOf(viewModel.yearFrom))
        }

        if (viewModel.yearTo != null) {
            yearToAdapter.choseYear(viewModel.yearTo, yearRange.indexOf(viewModel.yearTo))
            binding.yearToRecycler.scrollToPosition(yearRange.indexOf(viewModel.yearTo))
        }

    }

    private fun onYearFromClick(yearClicked: Int) {
        val savedYear = viewModel.yearFrom
        if (yearClicked != viewModel.yearFrom) {
            viewModel.yearFrom = yearClicked
            yearFromAdapter.choseYear(yearClicked, yearRange.indexOf(yearClicked))
            if (savedYear != null) {
                yearFromAdapter.notifyItemChanged(yearRange.indexOf(savedYear))
            }
        } else {
            viewModel.yearFrom = null
            yearFromAdapter.choseYear(null, yearRange.indexOf(yearClicked))
        }
    }

    private fun onYearToClick(yearClicked: Int) {
        val savedYear = viewModel.yearTo
        if (yearClicked != savedYear) {
            viewModel.yearTo = yearClicked
            yearToAdapter.choseYear(yearClicked, yearRange.indexOf(yearClicked))
            if (savedYear != null) {
                yearToAdapter.notifyItemChanged(yearRange.indexOf(savedYear))
            }
        } else {
            viewModel.yearTo = null
            yearToAdapter.choseYear(null, yearRange.indexOf(yearClicked))
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


//    You can use for Next button:
//
//    mRecyclerView.getLayoutManager().scrollToPosition(linearLayoutManager.findLastVisibleItemPosition() + 1);

//    And for Previous Button:
//
//    mRecyclerView.getLayoutManager().scrollToPosition(linearLayoutManager.findFirstVisibleItemPosition() - 1);

}