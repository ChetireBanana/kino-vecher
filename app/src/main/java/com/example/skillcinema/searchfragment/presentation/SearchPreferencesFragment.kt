package com.example.skillcinema.searchfragment.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.skillcinema.databinding.FragmentSearchPreferencesBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SearchPreferencesFragment : Fragment() {

    private var _binding: FragmentSearchPreferencesBinding? = null
    private val binding get() = _binding!!

//    @Inject
//    lateinit var searchFragmentViewModelFactory: SearchFragmentViewModelFactory
//    private val viewModel: SearchFragmentViewModel by viewModels { searchFragmentViewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchPreferencesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        clickListeners()
    }

    private fun clickListeners() {
//        binding.usePreferencesButton.setOnClickListener {
//
//        }
//        binding.backButton.setOnClickListener {
//
//        }
        binding.yearPreferencesLayout.setOnClickListener {
            val action = SearchPreferencesFragmentDirections.actionSearchPreferencesFragmentToYearPickerFragment()
            findNavController().navigate(action)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}