package com.example.skillcinema.searchfragment.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.skillcinema.databinding.FragmentSearchPreferencesCountryGenrePickerBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CountryGenrePickerFragment: Fragment(){

    private var _binding: FragmentSearchPreferencesCountryGenrePickerBinding? = null
    val binding get() = _binding!!

    @Inject
    lateinit var searchFragmentViewModelFactory: SearchFragmentViewModelFactory
    private val viewModel: SearchFragmentViewModel by viewModels{searchFragmentViewModelFactory}

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchPreferencesCountryGenrePickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}