package com.example.skillcinema.personalpage.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillcinema.personalpage.data.PersonInfoDto
import com.example.skillcinema.data.models.PersonInfoFilmDto
import com.example.skillcinema.personalpage.domain.CollectPersonInfoUseCase
import com.example.skillcinema.PageState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class PersonalPageViewModel @Inject constructor(
    private val collectPersonInfoUseCase: CollectPersonInfoUseCase

) : ViewModel() {

    private var personInfo: PersonInfoDto? = null
    private var personInfoFilmography: List<PersonInfoFilmDto>? = null

    private val _personInfoFlow: MutableStateFlow<PersonInfoDto?> = MutableStateFlow(personInfo)
    val personInfoFlow = _personInfoFlow.asStateFlow()

    private val _personInfoFilmsFlow: MutableStateFlow<List<PersonInfoFilmDto>?> =
        MutableStateFlow(personInfoFilmography)
    val personInfoFilmsFlow = _personInfoFilmsFlow.asStateFlow()

    private val _personInfoErrorFlow: MutableStateFlow<List<String>?> =
        MutableStateFlow(null)
    val personInfoErrorFlow = _personInfoErrorFlow.asStateFlow()


    private val _personalPageStateFlow: MutableStateFlow<PageState> =
        MutableStateFlow(PageState.PageReady)
    val personalPageStateFlow = _personalPageStateFlow.asStateFlow()

    init {
        viewModelScope.launch {
            personInfoObserver()
            personInfoFilmsObserver()
            errorObserver()
        }
    }


    suspend fun getPersonInfo(personId: Int) {
        if (personInfo == null || personInfoFilmography == null) {
            viewModelScope.launch {
                collectPersonInfoUseCase.collectPersonInfo(personId)
            }
        }
    }


    private suspend fun personInfoObserver() {
        Log.d("personInfoObserver", "init")
        viewModelScope.launch {
            _personalPageStateFlow.value = PageState.PageLoading
            collectPersonInfoUseCase.personInfoFlow.collect {
                if (it != null) {
                    Log.d("PersonInfo", "${it.personId}")
                    personInfo = it
                    _personInfoFlow.value = it
                    _personalPageStateFlow.value = PageState.PageReady
                }
            }
        }
    }

    private suspend fun personInfoFilmsObserver() {
        viewModelScope.launch {
            collectPersonInfoUseCase.personInfoFilmsFlow.collectLatest { personInfoFilms ->
                if (personInfoFilms != null) {
                    personInfoFilmography = personInfoFilms
                    _personInfoFilmsFlow.value = personInfoFilms
                }
            }
        }
    }

    private suspend fun errorObserver() {
        viewModelScope.launch {
            collectPersonInfoUseCase.errorFlow.collect() { error ->
                if (error != null) {
                    _personInfoErrorFlow.value = error
                    _personalPageStateFlow.value = PageState.PageError
                }
            }
        }
    }
}
